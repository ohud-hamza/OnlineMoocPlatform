package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.UserPasswordChangeRequest;
import com.mooc.onlinemooc.dto.UserPasswordResetRequest;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.AuthTokenService;
import com.mooc.onlinemooc.service.UserService;
import com.mooc.onlinemooc.validation.PasswordPolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuditLogService auditLogService;

    private final AuthTokenService authTokenService;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService,
            AuthTokenService authTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.authTokenService = authTokenService;
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        // A soft deleted user behaves like a missing record
        return userRepository.findById(id)
                .filter(user -> !user.isDeleted())
                .orElseThrow(() ->
                        new NotFoundException("User not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findByDeletedFalse();
    }

    @Override
    public User updateUser(Long id, UserUpdateRequest request) {
        User existingUser = getUserById(id);

        // A field the caller left out is not a request to clear it
        if (request.fullName() != null && !request.fullName().isBlank()) {
            existingUser.setFullName(request.fullName().trim());
        }

        if (request.email() != null && !request.email().isBlank()) {
            existingUser.setEmail(request.email().trim());
        }

        return userRepository.save(existingUser);
    }

    @Override
    public void changePassword(
            Long id,
            String requesterEmail,
            UserPasswordChangeRequest request) {

        User user = getUserById(id);

        // Only the owner of the account may change its password
        if (!user.getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException(
                    "A password can only be changed by its owner");
        }

        String currentPassword = request.currentPassword();

        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "currentPassword must not be blank");
        }

        if (!passwordEncoder.matches(
                currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "currentPassword is incorrect");
        }

        PasswordPolicy.validate(request.newPassword());

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);

        auditLogService.record(
                "PASSWORD_CHANGED",
                "User",
                user.getId(),
                "email=" + user.getEmail()
                        + ", by=" + requesterEmail);
    }

    @Override
    public void resetPassword(
            Long id,
            String requesterEmail,
            UserPasswordResetRequest request) {

        User user = getUserById(id);

        // No ownership proof here: the caller is an administrator
        PasswordPolicy.validate(request.newPassword());

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);

        auditLogService.record(
                "PASSWORD_RESET",
                "User",
                user.getId(),
                "email=" + user.getEmail()
                        + ", by=" + requesterEmail);

        log.info("Administrator {} reset the password of user {}",
                requesterEmail,
                id);
    }

    @Override
    public void deleteUser(Long id) {
        User user = getUserById(id);

        // Soft deleting the only live administrator would lock everyone out
        if (user.getRole() == UserRole.ADMIN
                && userRepository.countByRoleAndDeletedFalse(
                        UserRole.ADMIN) <= 1) {

            throw new ConflictException(
                    "The last administrator cannot be deleted");
        }

        // Soft delete, the same way the instructor module does it
        user.setDeleted(true);

        userRepository.save(user);
    }

    @Override
    public User disableUser(Long id, String requesterEmail) {
        User user = getUserById(id);

        if (user.getStatus() == UserStatus.DISABLED) {
            throw new ConflictException(
                    "User is already disabled: " + id);
        }

        // Only live, enabled administrators count: disabling the last one
        // would lock everyone out, the same way a delete would
        if (user.getRole() == UserRole.ADMIN
                && user.getStatus() == UserStatus.ACTIVE
                && userRepository.countByRoleAndDeletedFalseAndStatus(
                        UserRole.ADMIN,
                        UserStatus.ACTIVE) <= 1) {

            throw new ConflictException(
                    "The last active administrator cannot be disabled");
        }

        user.setStatus(UserStatus.DISABLED);

        userRepository.save(user);

        // A disabled account must not keep a session that outlives the flag
        authTokenService.revokeAll(user);

        auditLogService.record(
                "USER_DISABLED",
                "User",
                user.getId(),
                "email=" + user.getEmail()
                        + ", by=" + requesterEmail);

        log.info("Administrator {} disabled user {}",
                requesterEmail,
                id);

        return user;
    }

    @Override
    public User enableUser(Long id, String requesterEmail) {
        User user = getUserById(id);

        if (user.getStatus() != UserStatus.DISABLED) {
            throw new ConflictException(
                    "User is not disabled: " + id);
        }

        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        auditLogService.record(
                "USER_ENABLED",
                "User",
                user.getId(),
                "email=" + user.getEmail()
                        + ", by=" + requesterEmail);

        log.info("Administrator {} enabled user {}",
                requesterEmail,
                id);

        return user;
    }
}