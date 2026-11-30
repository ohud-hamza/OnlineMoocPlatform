package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for starting the reset flow. The address is looked up but
 * never echoed back, so the endpoint cannot be used to test which accounts
 * exist.
 */
public record ForgotPasswordRequest(
        String email) {
}
