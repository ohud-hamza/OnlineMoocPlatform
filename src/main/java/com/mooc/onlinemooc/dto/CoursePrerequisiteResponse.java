package com.mooc.onlinemooc.dto;

/**
 * Outbound view of one prerequisite link, naming both courses so a caller
 * does not have to resolve the ids itself.
 */
public record CoursePrerequisiteResponse(
        Long id,
        Long courseId,
        String courseTitle,
        Long prerequisiteCourseId,
        String prerequisiteTitle,
        boolean required) {
}
