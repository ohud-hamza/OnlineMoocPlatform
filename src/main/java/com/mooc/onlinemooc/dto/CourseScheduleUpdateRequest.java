package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Inbound payload for an existing session. A field that is left out keeps its
 * current value, and a session is never moved to another course.
 */
public record CourseScheduleUpdateRequest(
        String title,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String timezone,
        String location,
        String meetingUrl,
        Integer capacity) {

    public boolean isEmpty() {
        return title == null
                && startAt == null
                && endAt == null
                && timezone == null
                && location == null
                && meetingUrl == null
                && capacity == null;
    }
}
