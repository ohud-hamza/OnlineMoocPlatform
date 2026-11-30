package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for opening an attempt. The student and the start time are
 * taken from the request context, never from the body.
 */
public record QuizAttemptStartRequest(Long quizId) {
}
