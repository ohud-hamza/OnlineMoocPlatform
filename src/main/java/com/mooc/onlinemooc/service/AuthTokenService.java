package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Owns the bearer tokens issued by /auth/login. The raw value is only ever
 * seen by the caller: everything the database holds is a digest.
 */
public interface AuthTokenService {

    record IssuedToken(String token, LocalDateTime expiresAt) {
    }

    // What the filter needs to build an Authentication without loading the
    // whole account on every request
    record TokenOwner(Long userId, String email, UserRole role) {
    }

    IssuedToken issue(User user);

    // Empty when the token is unknown, revoked or expired, or when the account
    // behind it is deleted or no longer active
    Optional<TokenOwner> resolve(String rawToken);

    void revoke(String rawToken);

    void revokeAll(User user);
}
