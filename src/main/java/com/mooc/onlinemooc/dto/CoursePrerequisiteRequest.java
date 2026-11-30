package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for linking a course to one of its prerequisites. A missing
 * required flag means the prerequisite is required.
 */
public record CoursePrerequisiteRequest(
        Long courseId,
        Long prerequisiteCourseId,
        Boolean required) {
}
