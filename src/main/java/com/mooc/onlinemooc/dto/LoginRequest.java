package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for a sign-in. The email address is the login name, exactly
 * like the HTTP Basic entry point, and the password is checked against the
 * stored BCrypt hash.
 */
public record LoginRequest(
        String email,
        String password) {
}
