package com.mooc.onlinemooc.service;

/**
 * The outbound side of the account flows. Implementations decide how a message
 * actually leaves the process; the callers only hand over the recipient, the
 * display name and the single use secret.
 */
public interface EmailService {

    void sendEmailVerification(
            String to,
            String fullName,
            String token);

    void sendPasswordReset(
            String to,
            String fullName,
            String token);

    void sendTwoFactorCode(
            String to,
            String fullName,
            String code);

    // Sent once the seat exists, so the student keeps a receipt of the
    // course the enrollment covers
    void sendEnrollmentConfirmation(
            String to,
            String fullName,
            String courseTitle);
}
