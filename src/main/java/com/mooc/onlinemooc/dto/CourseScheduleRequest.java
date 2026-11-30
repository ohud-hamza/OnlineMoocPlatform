package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Inbound payload for a live session of a course. The timezone is optional
 * and defaults to UTC, which keeps the stored window unambiguous.
 */
public record CourseScheduleRequest(
        Long courseId,
        String title,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String timezone,
        String location,
        String meetingUrl,
        Integer capacity) {
}
