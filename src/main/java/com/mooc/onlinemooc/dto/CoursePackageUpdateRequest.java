package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * Inbound payload for an existing course package. A field that is left out
 * keeps its current value, and the owning instructor cannot be changed.
 */
public record CoursePackageUpdateRequest(
        String title,
        String description,
        BigDecimal price) {

    public boolean isEmpty() {
        return title == null
                && description == null
                && price == null;
    }
}
