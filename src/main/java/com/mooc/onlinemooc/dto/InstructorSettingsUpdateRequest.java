package com.mooc.onlinemooc.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Inbound payload for the instructor settings an administrator maintains. A
 * field that is left out stays as it is, the same rule the user update
 * endpoint follows; the commission has its own endpoint because it is a
 * financial term.
 */
public record InstructorSettingsUpdateRequest(
        Boolean emailNotifications,
        Boolean courseAnnouncements,
        Boolean profileVisible,
        String timezone,
        String payoutCurrency) {

    public boolean isEmpty() {
        return emailNotifications == null
                && courseAnnouncements == null
                && profileVisible == null
                && timezone == null
                && payoutCurrency == null;
    }

    // Written into the audit detail so the trail shows what a request touched
    public String changedFields() {
        List<String> fields = new ArrayList<>();

        if (emailNotifications != null) {
            fields.add("emailNotifications");
        }

        if (courseAnnouncements != null) {
            fields.add("courseAnnouncements");
        }

        if (profileVisible != null) {
            fields.add("profileVisible");
        }

        if (timezone != null) {
            fields.add("timezone");
        }

        if (payoutCurrency != null) {
            fields.add("payoutCurrency");
        }

        return String.join(",", fields);
    }
}
