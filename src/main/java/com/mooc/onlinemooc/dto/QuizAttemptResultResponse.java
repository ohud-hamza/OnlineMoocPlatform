package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound view of an attempt after grading. The score is a percentage of the
 * marks of the paper and stays null while a written answer waits for manual
 * or peer grading.
 */
public record QuizAttemptResultResponse(
        Long attemptId,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentFullName,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        BigDecimal pointsAwarded,
        BigDecimal pointsPossible,
        BigDecimal score,
        Boolean passed,
        boolean timedOut,
        boolean pendingManualGrading,
        List<QuizAnswerResult> answers) {
}
