package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * Inbound payload for completing a peer review. The reviewer comes from the
 * request context, the marks and the remark from the body.
 */
public record PeerReviewSubmitRequest(
        BigDecimal awardedMarks,
        String comment) {
}
