package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.EnrollmentStatus;

import java.time.LocalDateTime;

/**
 * Outbound view of one enrollment. The student and the course travel as ids
 * with their display name, so no lazy relation ever reaches Jackson.
 */
public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentFullName,
        Long courseId,
        String courseTitle,
        EnrollmentStatus status,
        LocalDateTime enrolledAt,
        LocalDateTime completedAt) {
}
