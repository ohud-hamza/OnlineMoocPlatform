package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for registering an instructor. The password is sent in
 * clear text once and hashed before it reaches the database; role, status
 * and deleted are decided by the service, not by the caller.
 */
public record InstructorCreateRequest(
        String fullName,
        String email,
        String password) {
}
