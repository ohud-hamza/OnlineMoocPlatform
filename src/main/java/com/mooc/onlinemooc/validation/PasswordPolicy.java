package com.mooc.onlinemooc.validation;

import java.nio.charset.StandardCharsets;

/**
 * Rules applied to a password that a client sets through the API. The messages
 * name the field the caller sent the value under, which is newPassword for the
 * change and reset endpoints and password for registration.
 */
public final class PasswordPolicy {

    // Doubled from the usual minimum: the hash is the only thing left between
    // a leaked table and a working account
    public static final int MIN_LENGTH = 12;

    // BCrypt ignores everything past 72 bytes, so longer is not stronger
    public static final int MAX_BYTES = 72;

    private PasswordPolicy() {
    }

    public static void validate(String password) {
        validate("newPassword", password);
    }

    // Self registration sends the value as "password", so the caller names
    // the field the message should point at
    public static void validate(String fieldName, String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank");
        }

        if (password.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    fieldName + " must be at least " + MIN_LENGTH
                            + " characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new IllegalArgumentException(
                    fieldName + " must not be longer than "
                            + MAX_BYTES + " bytes");
        }

        if (password.chars().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException(
                    fieldName + " must contain at least one letter");
        }

        if (password.chars().noneMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                    fieldName + " must contain at least one digit");
        }
    }
}
