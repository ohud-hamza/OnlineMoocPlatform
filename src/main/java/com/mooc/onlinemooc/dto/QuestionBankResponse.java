package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Outbound view of one question bank. The questions travel as a count so the
 * payload stays small and no lazy relation reaches Jackson.
 */
public record QuestionBankResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String description,
        long questionCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
