package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.EnrollmentStatus;

import java.time.LocalDateTime;

/**
 * One line of a student's enrollment history: which course, in which state and
 * since when.
 */
public record EnrollmentHistoryResponse(
        Long enrollmentId,
        Long courseId,
        String courseTitle,
        EnrollmentStatus status,
        LocalDateTime enrolledAt,
        LocalDateTime completedAt) {
}
