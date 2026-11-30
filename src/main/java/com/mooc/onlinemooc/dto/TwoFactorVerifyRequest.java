package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for the second step of a two-factor sign-in: the id handed
 * out by /auth/login plus the six digit code that was mailed to the account.
 */
public record TwoFactorVerifyRequest(
        Long challengeId,
        String code) {
}
