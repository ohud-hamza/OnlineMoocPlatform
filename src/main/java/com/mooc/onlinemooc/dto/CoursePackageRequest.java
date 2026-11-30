package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * Inbound payload for a new course package. Only ids and values are accepted,
 * the entity itself is never bound from the request body.
 */
public record CoursePackageRequest(
        Long instructorId,
        String title,
        String description,
        BigDecimal price) {
}
