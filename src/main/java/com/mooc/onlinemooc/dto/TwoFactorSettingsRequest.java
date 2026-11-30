package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for switching two-factor authentication on or off. The
 * current password proves that the caller owns the account even when the
 * bearer token was picked up from somewhere else.
 */
public record TwoFactorSettingsRequest(
        String currentPassword) {
}
