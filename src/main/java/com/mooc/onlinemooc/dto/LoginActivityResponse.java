package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.LoginActivity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound representation of one sign-in attempt. The columns are copied from
 * the row instead of pointing back at the account, so a history entry can be
 * serialized without loading a lazy user.
 */
public record LoginActivityResponse(
        Long id,
        Long userId,
        String email,
        boolean successful,
        String reason,
        String ipAddress,
        String userAgent,
        LocalDateTime occurredAt) {

    public static LoginActivityResponse from(LoginActivity activity) {
        return new LoginActivityResponse(
                activity.getId(),
                activity.getUserId(),
                activity.getEmail(),
                activity.isSuccessful(),
                activity.getReason(),
                activity.getIpAddress(),
                activity.getUserAgent(),
                activity.getOccurredAt());
    }

    public static List<LoginActivityResponse> from(
            List<LoginActivity> activities) {
        return activities.stream()
                .map(LoginActivityResponse::from)
                .toList();
    }
}
