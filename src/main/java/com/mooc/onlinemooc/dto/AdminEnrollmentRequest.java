package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for a seat granted by an administrator. The affected student
 * is named explicitly here because the caller is not the student, and the note
 * is optional: it lands in the audit trail next to the acting administrator.
 */
public record AdminEnrollmentRequest(
        Long studentId,
        Long courseId,
        String note) {
}
