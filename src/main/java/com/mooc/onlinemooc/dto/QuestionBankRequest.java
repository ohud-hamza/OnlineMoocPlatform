package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for opening a question bank on a course.
 */
public record QuestionBankRequest(
        Long courseId,
        String title,
        String description) {
}
