package com.mooc.onlinemooc.dto;

/**
 * Inbound profile update payload. It carries only the fields a caller is
 * allowed to change: without id, passwordHash, role, status and deleted on
 * the record, Jackson cannot mass assign them from the request body.
 * A null field means "leave the current value unchanged".
 */
public record UserUpdateRequest(
        String fullName,
        String email) {
}
