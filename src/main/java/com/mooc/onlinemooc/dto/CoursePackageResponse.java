package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.CourseStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound view of a package, carrying ids instead of the lazy instructor
 * entity so the payload no longer depends on an open session.
 */
public record CoursePackageResponse(
        Long id,
        Long instructorId,
        String instructorName,
        String title,
        String description,
        BigDecimal price,
        CourseStatus status,
        long itemCount,
        LocalDateTime publishedAt,
        LocalDateTime createdAt) {
}
