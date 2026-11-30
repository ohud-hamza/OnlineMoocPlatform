package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.PeerReviewStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound view of one peer review, with the answer it covers and the marks
 * the reviewer awarded.
 */
public record PeerReviewResponse(
        Long id,
        Long answerId,
        Long attemptId,
        Long questionId,
        String questionText,
        String answerText,
        Long reviewerId,
        String reviewerFullName,
        PeerReviewStatus status,
        BigDecimal marksPossible,
        BigDecimal awardedMarks,
        String comment,
        LocalDateTime assignedAt,
        LocalDateTime completedAt) {
}
