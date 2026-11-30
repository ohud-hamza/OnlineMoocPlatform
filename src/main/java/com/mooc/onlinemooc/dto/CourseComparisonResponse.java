package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.CourseStatus;

import java.math.BigDecimal;

/**
 * One column of a side-by-side comparison. The figures are counted at request
 * time, so the payload is self contained instead of pointing at entities.
 */
public record CourseComparisonResponse(
        Long courseId,
        String title,
        String thumbnailUrl,
        BigDecimal price,
        CourseStatus status,
        String categoryName,
        String instructorName,
        int lessonCount,
        long totalDurationSeconds,
        long enrollmentCount,
        long reviewCount,
        BigDecimal averageRating,
        long prerequisiteCount,
        long wishlistCount) {
}
