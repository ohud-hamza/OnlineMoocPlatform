package com.mooc.onlinemooc.dto;

import java.util.List;

/**
 * Inbound payload for grading the written answers of a submitted attempt.
 */
public record QuizAttemptGradeRequest(
        List<QuizAnswerGrade> grades) {
}
