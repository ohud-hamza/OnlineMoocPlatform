package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;

import java.time.LocalDateTime;

/**
 * Outbound representation of a completed sign-in. The token is the bearer
 * credential every other endpoint accepts; it is deliberately absent while a
 * second factor is pending, in which case only the challenge id is returned.
 */
public record LoginResponse(
        String token,
        String tokenType,
        LocalDateTime expiresAt,
        Long userId,
        String fullName,
        String email,
        UserRole role,
        boolean emailVerified,
        boolean twoFactorRequired,
        Long twoFactorChallengeId) {

    public static final String BEARER = "Bearer";

    public static LoginResponse authenticated(
            User user,
            String token,
            LocalDateTime expiresAt) {

        return new LoginResponse(
                token,
                BEARER,
                expiresAt,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified(),
                false,
                null);
    }

    // No token yet: the caller completes the second factor with the
    // challenge id through /auth/2fa/verify
    public static LoginResponse twoFactorPending(
            User user,
            Long challengeId) {

        return new LoginResponse(
                null,
                null,
                null,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified(),
                true,
                challengeId);
    }
}
