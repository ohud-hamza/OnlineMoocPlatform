package com.mooc.onlinemooc.dto;

/**
 * Outbound view of one course inside a package.
 */
public record CoursePackageItemResponse(
        Long id,
        Long packageId,
        Long courseId,
        String courseTitle,
        Integer sortOrder) {
}
