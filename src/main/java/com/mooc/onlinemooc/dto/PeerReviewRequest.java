package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for handing one written answer of an attempt to a peer
 * reviewer.
 */
public record PeerReviewRequest(
        Long answerId,
        Long reviewerId) {
}
