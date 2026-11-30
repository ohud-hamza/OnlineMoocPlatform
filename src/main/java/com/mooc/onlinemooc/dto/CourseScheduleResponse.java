package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Outbound view of one scheduled session.
 */
public record CourseScheduleResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String timezone,
        String location,
        String meetingUrl,
        Integer capacity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
