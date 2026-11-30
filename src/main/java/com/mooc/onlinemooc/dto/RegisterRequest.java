package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for self registration. The password is sent in clear text
 * once and hashed before it reaches the database; role, status and the flags
 * on the account are decided by the service, not by the caller.
 */
public record RegisterRequest(
        String fullName,
        String email,
        String password) {
}
