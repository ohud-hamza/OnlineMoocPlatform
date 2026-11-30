package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * Outbound view of one wishlist entry.
 */
public record CourseWishlistResponse(
        Long id,
        Long userId,
        Long courseId,
        String courseTitle,
        LocalDateTime createdAt) {
}
