package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for an administrator initiated password reset. There is no
 * currentPassword on purpose: the caller is an administrator recovering an
 * account whose owner cannot prove ownership.
 */
public record UserPasswordResetRequest(
        String newPassword) {
}
