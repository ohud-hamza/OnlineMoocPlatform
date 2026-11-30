package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound view of one assignment's numbers: how much of the class handed in,
 * how much of it arrived late, and how the marked work is spread. A figure
 * that has nothing to average yet is null rather than zero.
 */
public record AssignmentAnalyticsResponse(
        Long assignmentId,
        String title,
        Long courseId,
        LocalDateTime dueAt,
        BigDecimal maximumMarks,
        long enrolledStudents,
        long submittedStudents,
        long submissionCount,
        long attemptCount,
        long lateSubmissions,
        long gradedSubmissions,
        long pendingGrading,
        BigDecimal averageGrade,
        BigDecimal highestGrade,
        BigDecimal lowestGrade,
        BigDecimal submissionRate) {
}
