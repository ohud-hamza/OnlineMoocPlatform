package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Outbound view of one window of a quiz.
 */
public record QuizScheduleResponse(
        Long id,
        Long quizId,
        String quizTitle,
        LocalDateTime openAt,
        LocalDateTime closeAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
