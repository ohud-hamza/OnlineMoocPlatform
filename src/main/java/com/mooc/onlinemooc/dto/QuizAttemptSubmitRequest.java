package com.mooc.onlinemooc.dto;

import java.util.List;

/**
 * Inbound payload for submitting an attempt. It carries answers only: the
 * score is computed by the server from the stored paper.
 */
public record QuizAttemptSubmitRequest(
        List<QuizAnswerSubmission> answers) {
}
