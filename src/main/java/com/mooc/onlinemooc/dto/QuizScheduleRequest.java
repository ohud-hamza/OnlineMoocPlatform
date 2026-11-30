package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Inbound payload for publishing the window in which a quiz accepts attempts.
 */
public record QuizScheduleRequest(
        Long quizId,
        LocalDateTime openAt,
        LocalDateTime closeAt) {
}
