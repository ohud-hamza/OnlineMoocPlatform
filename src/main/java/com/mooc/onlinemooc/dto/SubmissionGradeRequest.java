package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * Inbound payload for marking a submission. The marker and the marking time
 * come from the request that carries it, so only the mark and the feedback
 * travel in the body.
 */
public record SubmissionGradeRequest(
        BigDecimal grade,
        String feedback) {
}
