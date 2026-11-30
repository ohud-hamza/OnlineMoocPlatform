package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.InstructorSettings;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound representation of the administrative instructor settings. The
 * instructor is identified by id only, so a response never drags the lazy
 * account into serialization.
 */
public record InstructorSettingsResponse(
        Long id,
        Long instructorId,
        BigDecimal commissionRate,
        String payoutCurrency,
        boolean emailNotifications,
        boolean courseAnnouncements,
        boolean profileVisible,
        String timezone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static InstructorSettingsResponse from(
            InstructorSettings settings,
            Long instructorId) {

        return new InstructorSettingsResponse(
                settings.getId(),
                instructorId,
                settings.getCommissionRate(),
                settings.getPayoutCurrency(),
                settings.isEmailNotifications(),
                settings.isCourseAnnouncements(),
                settings.isProfileVisible(),
                settings.getTimezone(),
                settings.getCreatedAt(),
                settings.getUpdatedAt());
    }
}
