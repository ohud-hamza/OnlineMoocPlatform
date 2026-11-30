package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for a student enrolling themselves. The student is always the
 * signed-in account, never part of the body. The order is only needed for a
 * paid course and has to be a paid order that contains the course.
 */
public record EnrollmentRequest(
        Long courseId,
        Long orderId) {
}
