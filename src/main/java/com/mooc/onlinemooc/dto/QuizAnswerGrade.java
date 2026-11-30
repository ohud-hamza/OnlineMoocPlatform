package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * One instructor award for a written answer. The mark can never exceed the
 * marks of the question, and the server refuses it beyond that.
 */
public record QuizAnswerGrade(
        Long questionId,
        BigDecimal awardedMarks,
        String feedback) {
}
