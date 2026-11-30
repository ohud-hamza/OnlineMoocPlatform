package com.mooc.onlinemooc.dto;

/**
 * Inbound payload that finishes the registration step by proving the caller
 * can read the mailbox they signed up with.
 */
public record EmailVerificationRequest(
        String token) {
}
