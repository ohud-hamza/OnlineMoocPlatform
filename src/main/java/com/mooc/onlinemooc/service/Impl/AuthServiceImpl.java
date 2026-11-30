package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.ForgotPasswordRequest;
import com.mooc.onlinemooc.dto.LoginRequest;
import com.mooc.onlinemooc.dto.LoginResponse;
import com.mooc.onlinemooc.dto.RegisterRequest;
import com.mooc.onlinemooc.dto.ResetPasswordRequest;
import com.mooc.onlinemooc.dto.TwoFactorSettingsRequest;
import com.mooc.onlinemooc.dto.TwoFactorVerifyRequest;
import com.mooc.onlinemooc.entity.EmailVerificationToken;
import com.mooc.onlinemooc.entity.PasswordResetToken;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.EmailVerificationTokenRepository;
import com.mooc.onlinemooc.repository.PasswordResetTokenRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.AuthService;
import com.mooc.onlinemooc.service.AuthTokenService;
import com.mooc.onlinemooc.service.EmailService;
import com.mooc.onlinemooc.service.LoginActivityService;
import com.mooc.onlinemooc.service.TwoFactorService;
import com.mooc.onlinemooc.util.TokenHasher;
import com.mooc.onlinemooc.validation.PasswordPolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * The account flows behind /auth. Failure branches that leave a login activity
 * row rely on the tracking service opening its own transaction, so this class
 * only marks the methods that actually need one - a blanket class level
 * @Transactional would roll the rejected attempt back with the exception.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log =
            LoggerFactory.getLogger(AuthServiceImpl.class);

    private static final String REASON_BAD_CREDENTIALS = "BAD_CREDENTIALS";

    private static final String REASON_ACCOUNT_DISABLED = "ACCOUNT_DISABLED";

    private static final String REASON_TWO_FACTOR = "TWO_FACTOR";

    private final UserRepository userRepository;

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final EmailVerificationTokenRepository
            emailVerificationTokenRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final AuthTokenService authTokenService;

    private final LoginActivityService loginActivityService;

    private final TwoFactorService twoFactorService;

    private final EmailService emailService;

    private final AuditLogService auditLogService;

    private final Duration resetTokenTtl;

    private final Duration verificationTokenTtl;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailVerificationTokenRepository
                    emailVerificationTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            AuthTokenService authTokenService,
            LoginActivityService loginActivityService,
            TwoFactorService twoFactorService,
            EmailService emailService,
            AuditLogService auditLogService,
            @Value("${app.auth.reset-token-ttl-minutes:30}")
            long resetTokenTtlMinutes,
            @Value("${app.auth.verification-token-ttl-hours:24}")
            long verificationTokenTtlHours) {

        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailVerificationTokenRepository =
                emailVerificationTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.authTokenService = authTokenService;
        this.loginActivityService = loginActivityService;
        this.twoFactorService = twoFactorService;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.resetTokenTtl = Duration.ofMinutes(resetTokenTtlMinutes);
        this.verificationTokenTtl =
                Duration.ofHours(verificationTokenTtlHours);
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String fullName = request.fullName();

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "fullName must not be blank");
        }

        String email = normalizeEmail(request.email());

        PasswordPolicy.validate("password", request.password());

        // A soft deleted row keeps its address reserved, so the unique
        // constraint would answer the same way
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "An account already exists for " + email);
        }

        User user = new User();

        user.setFullName(fullName.trim());
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.password()));
        // Self registration never chooses a role or a status
        user.setRole(UserRole.STUDENT);
        user.setStatus(UserStatus.ACTIVE);
        user.setDeleted(false);
        user.setEmailVerified(false);
        user.setTwoFactorEnabled(false);

        userRepository.save(user);

        auditLogService.record(
                "USER_REGISTERED",
                "User",
                user.getId(),
                "email=" + email);

        sendVerificationEmail(user);

        return issueToken(user);
    }

    @Override
    @Transactional
    public LoginResponse login(
            LoginRequest request,
            String ipAddress,
            String userAgent) {

        String email = normalizeEmail(request.email());
        String password = request.password();

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "password must not be blank");
        }

        // Resolved before authentication so a rejected attempt can be
        // attributed to the account it named
        User user = userRepository.findByEmail(email)
                .filter(candidate -> !candidate.isDeleted())
                .orElse(null);

        User authenticatedUser;

        try {
            Authentication authentication = authenticationManager
                    .authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    password));

            authenticatedUser = userRepository
                    .findByEmail(authentication.getName())
                    .orElseThrow(() -> new NotFoundException(
                            "User not found: " + email));
        } catch (DisabledException exception) {
            recordActivity(
                    user,
                    email,
                    false,
                    REASON_ACCOUNT_DISABLED,
                    ipAddress,
                    userAgent);

            throw new AccessDeniedException("This account is disabled");
        } catch (AuthenticationException exception) {
            recordActivity(
                    user,
                    email,
                    false,
                    REASON_BAD_CREDENTIALS,
                    ipAddress,
                    userAgent);

            throw exception;
        }

        if (authenticatedUser.isTwoFactorEnabled()) {
            TwoFactorService.Challenge challenge =
                    twoFactorService.startChallenge(authenticatedUser);

            emailService.sendTwoFactorCode(
                    authenticatedUser.getEmail(),
                    authenticatedUser.getFullName(),
                    challenge.code());

            return LoginResponse.twoFactorPending(
                    authenticatedUser,
                    challenge.challengeId());
        }

        recordActivity(
                authenticatedUser,
                email,
                true,
                null,
                ipAddress,
                userAgent);

        return issueToken(authenticatedUser);
    }

    // The wrong code branch throws, so the outer boundary has to keep the
    // attempt counter that TwoFactorService already stored
    @Override
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public LoginResponse verifyTwoFactor(
            TwoFactorVerifyRequest request,
            String ipAddress,
            String userAgent) {

        User user = twoFactorService.verify(
                request.challengeId(),
                request.code());

        recordActivity(
                user,
                user.getEmail(),
                true,
                REASON_TWO_FACTOR,
                ipAddress,
                userAgent);

        return issueToken(user);
    }

    @Override
    @Transactional
    public void logout(String rawToken) {
        authTokenService.revoke(rawToken);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email)
                .filter(candidate -> !candidate.isDeleted())
                .orElse(null);

        // The endpoint answers the same way whether or not the address has an
        // account, so it cannot be used to enumerate them
        if (user == null) {
            log.info("Password reset requested for unknown address {}", email);
            return;
        }

        String rawToken = TokenHasher.generate();

        PasswordResetToken token = new PasswordResetToken();

        token.setUser(user);
        token.setTokenHash(TokenHasher.hash(rawToken));
        token.setExpiresAt(LocalDateTime.now().plus(resetTokenTtl));

        passwordResetTokenRepository.save(token);

        emailService.sendPasswordReset(
                user.getEmail(),
                user.getFullName(),
                rawToken);

        auditLogService.record(
                "PASSWORD_RESET_REQUESTED",
                "User",
                user.getId(),
                "email=" + email);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordPolicy.validate(request.newPassword());

        String rawToken = request.token();

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("token must not be blank");
        }

        PasswordResetToken token = passwordResetTokenRepository
                .findByTokenHash(TokenHasher.hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException(
                        "The reset link is invalid or has expired"));

        if (token.getUsedAt() != null) {
            throw new ConflictException(
                    "This reset link has already been used");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException("This reset link has expired");
        }

        User user = token.getUser();

        if (user.isDeleted()) {
            throw new NotFoundException(
                    "User not found: " + user.getId());
        }

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);

        // The link is single use: the row keeps the instant it was spent
        token.setUsedAt(LocalDateTime.now());

        passwordResetTokenRepository.save(token);

        // Every session opened with the old password ends here
        authTokenService.revokeAll(user);

        auditLogService.record(
                "PASSWORD_RESET_CONSUMED",
                "User",
                user.getId(),
                "email=" + user.getEmail() + ", via=reset-token");

        log.info("User {} reset the password through a mailed link",
                user.getId());
    }

    @Override
    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("token must not be blank");
        }

        EmailVerificationToken token = emailVerificationTokenRepository
                .findByTokenHash(TokenHasher.hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException(
                        "The verification link is invalid"));

        if (token.getUsedAt() != null) {
            throw new ConflictException(
                    "This verification link has already been used");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException(
                    "This verification link has expired");
        }

        User user = token.getUser();

        if (user.isDeleted()) {
            throw new NotFoundException("User not found: " + user.getId());
        }

        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        token.setUsedAt(LocalDateTime.now());

        emailVerificationTokenRepository.save(token);

        auditLogService.record(
                "EMAIL_VERIFIED",
                "User",
                user.getId(),
                "email=" + user.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser(String requesterEmail) {
        return userRepository.findByEmail(requesterEmail)
                .filter(user -> !user.isDeleted())
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + requesterEmail));
    }

    @Override
    @Transactional
    public void changeTwoFactor(
            String requesterEmail,
            boolean enabled,
            TwoFactorSettingsRequest request) {

        User user = getCurrentUser(requesterEmail);

        String currentPassword =
                request == null ? null : request.currentPassword();

        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "currentPassword must not be blank");
        }

        if (!passwordEncoder.matches(
                currentPassword, user.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "currentPassword is incorrect");
        }

        if (user.isTwoFactorEnabled() == enabled) {
            throw new ConflictException(
                    "Two-factor authentication is already "
                            + (enabled ? "enabled" : "disabled"));
        }

        user.setTwoFactorEnabled(enabled);

        userRepository.save(user);

        auditLogService.record(
                enabled ? "TWO_FACTOR_ENABLED" : "TWO_FACTOR_DISABLED",
                "User",
                user.getId(),
                "email=" + user.getEmail());
    }

    private LoginResponse issueToken(User user) {
        AuthTokenService.IssuedToken issuedToken =
                authTokenService.issue(user);

        return LoginResponse.authenticated(
                user,
                issuedToken.token(),
                issuedToken.expiresAt());
    }

    private void sendVerificationEmail(User user) {
        String rawToken = TokenHasher.generate();

        EmailVerificationToken token = new EmailVerificationToken();

        token.setUser(user);
        token.setTokenHash(TokenHasher.hash(rawToken));
        token.setExpiresAt(LocalDateTime.now().plus(verificationTokenTtl));

        emailVerificationTokenRepository.save(token);

        emailService.sendEmailVerification(
                user.getEmail(),
                user.getFullName(),
                rawToken);
    }

    private void recordActivity(
            User user,
            String email,
            boolean successful,
            String reason,
            String ipAddress,
            String userAgent) {

        recordActivity(
                user == null ? null : user.getId(),
                email,
                successful,
                reason,
                ipAddress,
                userAgent);
    }

    // Tracking must never decide whether a sign-in succeeds
    private void recordActivity(
            Long userId,
            String email,
            boolean successful,
            String reason,
            String ipAddress,
            String userAgent) {

        try {
            loginActivityService.record(
                    userId,
                    email,
                    successful,
                    reason,
                    ipAddress,
                    userAgent);
        } catch (RuntimeException exception) {
            log.warn("Could not record a login activity for {}",
                    email,
                    exception);
        }
    }

    private static String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "email must not be blank");
        }

        return email.trim();
    }
}
