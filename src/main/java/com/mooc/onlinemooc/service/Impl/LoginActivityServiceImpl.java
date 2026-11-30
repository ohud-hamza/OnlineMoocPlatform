package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.LoginActivity;
import com.mooc.onlinemooc.repository.LoginActivityRepository;
import com.mooc.onlinemooc.service.LoginActivityService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoginActivityServiceImpl implements LoginActivityService {

    // Matches the email column, a rejected attempt may carry any address
    private static final int MAX_EMAIL_LENGTH = 190;

    private final LoginActivityRepository loginActivityRepository;

    public LoginActivityServiceImpl(
            LoginActivityRepository loginActivityRepository) {

        this.loginActivityRepository = loginActivityRepository;
    }

    // REQUIRES_NEW: a rejected sign-in ends in an exception that rolls the
    // login back, and the row describing the rejection has to commit anyway
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(
            Long userId,
            String email,
            boolean successful,
            String reason,
            String ipAddress,
            String userAgent) {

        LoginActivity activity = new LoginActivity();

        activity.setUserId(userId);
        activity.setEmail(truncate(email));
        activity.setSuccessful(successful);
        activity.setReason(reason);
        activity.setIpAddress(ipAddress);
        activity.setUserAgent(userAgent);

        loginActivityRepository.save(activity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginActivity> getRecentForUser(Long userId) {
        return loginActivityRepository
                .findTop20ByUserIdOrderByOccurredAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginActivity> getHistoryForUser(Long userId) {
        return loginActivityRepository
                .findByUserIdOrderByOccurredAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginActivity> getAllRecent() {
        return loginActivityRepository
                .findTop100ByOrderByOccurredAtDesc();
    }

    private static String truncate(String email) {

        if (email == null) {
            return "";
        }

        return email.length() <= MAX_EMAIL_LENGTH
                ? email
                : email.substring(0, MAX_EMAIL_LENGTH);
    }
}
