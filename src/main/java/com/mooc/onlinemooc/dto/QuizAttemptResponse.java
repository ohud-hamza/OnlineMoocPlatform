package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound view of one attempt row, without the per-question breakdown.
 */
public record QuizAttemptResponse(
        Long id,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentFullName,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        BigDecimal score,
        Boolean passed,
        boolean pendingManualGrading) {
}
