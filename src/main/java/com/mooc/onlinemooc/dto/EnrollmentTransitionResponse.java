package com.mooc.onlinemooc.dto;

import java.time.LocalDateTime;

/**
 * One audited transition of an enrollment. The trail outlives the row itself,
 * because cancelling an enrollment deletes it.
 */
public record EnrollmentTransitionResponse(
        Long auditLogId,
        String action,
        String details,
        String actorEmail,
        LocalDateTime recordedAt) {
}
