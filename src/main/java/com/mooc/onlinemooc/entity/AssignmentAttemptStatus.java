package com.mooc.onlinemooc.entity;

/**
 * Where a single hand-in stands: an attempt exists from the moment the work is
 * handed in, and the grade of the submission it carries decides whether it is
 * still waiting for a marker.
 */
public enum AssignmentAttemptStatus {
    IN_PROGRESS,
    SUBMITTED,
    GRADED
}
