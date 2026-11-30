package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for saving a course to a user's wishlist.
 */
public record CourseWishlistRequest(
        Long userId,
        Long courseId) {
}
