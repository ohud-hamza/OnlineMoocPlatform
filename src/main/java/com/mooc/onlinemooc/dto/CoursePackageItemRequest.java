package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for adding a course to a package. The sort order is
 * optional and falls back to the end of the current list.
 */
public record CoursePackageItemRequest(
        Long courseId,
        Integer sortOrder) {
}
