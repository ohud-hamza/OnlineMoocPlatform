package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.TwoFactorChallenge;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.TwoFactorChallengeRepository;
import com.mooc.onlinemooc.service.TwoFactorService;
import com.mooc.onlinemooc.util.TokenHasher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class TwoFactorServiceImpl implements TwoFactorService {

    // Six digits are only 20 bits, so the number of wrong guesses is capped
    private static final int MAX_ATTEMPTS = 5;

    private static final int CODE_BOUND = 1_000_000;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final TwoFactorChallengeRepository twoFactorChallengeRepository;

    private final Duration ttl;

    public TwoFactorServiceImpl(
            TwoFactorChallengeRepository twoFactorChallengeRepository,
            @Value("${app.auth.two-factor-code-ttl-minutes:10}")
            long ttlMinutes) {

        this.twoFactorChallengeRepository = twoFactorChallengeRepository;
        this.ttl = Duration.ofMinutes(ttlMinutes);
    }

    @Override
    @Transactional
    public Challenge startChallenge(User user) {
        String code = String.format("%06d", RANDOM.nextInt(CODE_BOUND));

        TwoFactorChallenge challenge = new TwoFactorChallenge();

        challenge.setUser(user);
        challenge.setCodeHash(TokenHasher.hash(code));
        challenge.setExpiresAt(LocalDateTime.now().plus(ttl));

        twoFactorChallengeRepository.save(challenge);

        return new Challenge(challenge.getId(), code);
    }

    // A wrong code still has to count, so the increment is committed even
    // though the exception tells the caller the code did not match
    @Override
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public User verify(Long challengeId, String code) {

        if (challengeId == null) {
            throw new IllegalArgumentException(
                    "challengeId must not be null");
        }

        if (code == null || !code.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "code must be the six digit value from the email");
        }

        TwoFactorChallenge challenge = twoFactorChallengeRepository
                .findById(challengeId)
                .orElseThrow(() -> new NotFoundException(
                        "Two-factor challenge not found: " + challengeId));

        LocalDateTime now = LocalDateTime.now();

        if (challenge.getConsumedAt() != null) {
            throw new ConflictException(
                    "This two-factor challenge has already been used");
        }

        if (challenge.getExpiresAt().isBefore(now)) {
            throw new ConflictException(
                    "This two-factor challenge has expired");
        }

        if (challenge.getAttempts() >= MAX_ATTEMPTS) {
            throw new ConflictException(
                    "Too many incorrect codes, sign in again");
        }

        if (!challenge.getCodeHash().equals(TokenHasher.hash(code))) {
            challenge.setAttempts(challenge.getAttempts() + 1);

            twoFactorChallengeRepository.save(challenge);

            throw new IllegalArgumentException("The code is incorrect");
        }

        challenge.setConsumedAt(now);

        twoFactorChallengeRepository.save(challenge);

        User user = challenge.getUser();

        if (user.isDeleted() || user.getStatus() != UserStatus.ACTIVE) {
            throw new AccessDeniedException("This account is not active");
        }

        return user;
    }
}
