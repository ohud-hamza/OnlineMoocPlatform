package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.LoginActivity;

import java.util.List;

/**
 * Records every sign-in attempt, successful or rejected, and reads the history
 * back for the account owner and for an administrator.
 */
public interface LoginActivityService {

    // userId is null when the attempt named an address without an account
    void record(
            Long userId,
            String email,
            boolean successful,
            String reason,
            String ipAddress,
            String userAgent);

    List<LoginActivity> getRecentForUser(Long userId);

    // Every attempt recorded for the account, for the administrative view
    List<LoginActivity> getHistoryForUser(Long userId);

    List<LoginActivity> getAllRecent();
}
