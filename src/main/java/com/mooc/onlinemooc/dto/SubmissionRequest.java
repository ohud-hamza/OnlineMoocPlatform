package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for handing in an assignment. The student is always the
 * signed-in account and the hand-in time is always the server clock, so
 * neither of them is part of the body. A hand-in carries the written answer,
 * the path of an uploaded file, or both.
 */
public record SubmissionRequest(
        Long assignmentId,
        String fileUrl,
        String submissionText) {
}
