package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for finishing the reset flow: the single use token that was
 * mailed out plus the new password, which is hashed with BCrypt before it is
 * stored.
 */
public record ResetPasswordRequest(
        String token,
        String newPassword) {
}
