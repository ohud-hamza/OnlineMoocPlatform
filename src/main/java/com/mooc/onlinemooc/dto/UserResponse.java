package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound representation of a user. Deliberately has no passwordHash and
 * no soft-delete flag, so serializing a user can never leak credentials.
 */
public record UserResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        UserStatus status,
        boolean emailVerified,
        boolean twoFactorEnabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.isEmailVerified(),
                user.isTwoFactorEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    public static List<UserResponse> from(List<User> users) {
        return users.stream()
                .map(UserResponse::from)
                .toList();
    }
}
