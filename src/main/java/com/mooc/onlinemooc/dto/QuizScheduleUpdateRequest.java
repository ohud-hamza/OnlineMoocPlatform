package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Inbound payload for moving a published window. A null field keeps the
 * current value.
 */
public record QuizScheduleUpdateRequest(
        LocalDateTime openAt,
        LocalDateTime closeAt) {

    public boolean isEmpty() {
        return openAt == null && closeAt == null;
    }
}
