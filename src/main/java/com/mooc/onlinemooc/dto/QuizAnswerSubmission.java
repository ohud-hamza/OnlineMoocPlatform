package com.mooc.onlinemooc.dto;

/**
 * One answer as the student types it: an option id for an objective question,
 * a text for a written one.
 */
public record QuizAnswerSubmission(
        Long questionId,
        Long optionId,
        String answerText) {
}
