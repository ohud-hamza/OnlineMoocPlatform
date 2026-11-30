package com.mooc.onlinemooc.dto;

/**
 * Inbound payload for renaming a question bank. A null field keeps the
 * current value.
 */
public record QuestionBankUpdateRequest(
        String title,
        String description) {

    public boolean isEmpty() {
        return title == null && description == null;
    }
}
