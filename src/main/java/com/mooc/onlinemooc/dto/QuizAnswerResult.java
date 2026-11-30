package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * The graded outcome of one question of the paper. A null award with
 * pendingManualGrading set means the question is waiting for a human.
 */
public record QuizAnswerResult(
        Long questionId,
        String questionText,
        BigDecimal marksPossible,
        BigDecimal marksAwarded,
        boolean correct,
        boolean pendingManualGrading,
        String feedback) {
}
