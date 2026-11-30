package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound view of a freshly opened attempt: the paper, the attempt number and
 * the moment the server closes it.
 */
public record QuizAttemptStartResponse(
        Long attemptId,
        Long quizId,
        String quizTitle,
        long attemptNumber,
        LocalDateTime startedAt,
        LocalDateTime expiresAt,
        List<QuizQuestionView> questions) {
}
