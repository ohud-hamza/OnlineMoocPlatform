package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for a password change. The current password is proof that
 * the caller owns the account, and it is verified before the new one is
 * hashed and stored.
 */
public record UserPasswordChangeRequest(
        String currentPassword,
        String newPassword) {
}
