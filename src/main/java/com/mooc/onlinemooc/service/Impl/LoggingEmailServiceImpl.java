package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.service.EmailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Writes the verification and reset messages to the application log instead of
 * a mailbox. The project has no SMTP relay on the classpath, and logging keeps
 * the whole flow usable end to end (the link or code is right there in
 * target/app.log). Replace this bean with a JavaMailSender implementation once
 * real delivery is available - the callers only depend on {@link EmailService}.
 */
@Service
public class LoggingEmailServiceImpl implements EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingEmailServiceImpl.class);

    private final String from;

    private final String publicBaseUrl;

    public LoggingEmailServiceImpl(
            @Value("${app.mail.from:no-reply@mooc.local}") String from,
            @Value("${app.mail.public-base-url:http://localhost:3000}")
            String publicBaseUrl) {

        this.from = from;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    @Override
    public void sendEmailVerification(
            String to,
            String fullName,
            String token) {

        log.info("Email from {} to {} ({}) - verify the address with {}{}",
                from,
                to,
                fullName,
                publicBaseUrl,
                "/verify-email?token=" + token);
    }

    @Override
    public void sendPasswordReset(
            String to,
            String fullName,
            String token) {

        log.info("Email from {} to {} ({}) - reset the password with {}{}",
                from,
                to,
                fullName,
                publicBaseUrl,
                "/reset-password?token=" + token);
    }

    @Override
    public void sendTwoFactorCode(
            String to,
            String fullName,
            String code) {

        log.info("Email from {} to {} ({}) - the sign-in code is {}",
                from,
                to,
                fullName,
                code);
    }

    @Override
    public void sendEnrollmentConfirmation(
            String to,
            String fullName,
            String courseTitle) {

        log.info("Email from {} to {} ({}) - enrollment confirmed for {}",
                from,
                to,
                fullName,
                courseTitle);
    }
}
