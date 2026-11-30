package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.ForgotPasswordRequest;
import com.mooc.onlinemooc.dto.LoginRequest;
import com.mooc.onlinemooc.dto.LoginResponse;
import com.mooc.onlinemooc.dto.RegisterRequest;
import com.mooc.onlinemooc.dto.ResetPasswordRequest;
import com.mooc.onlinemooc.dto.TwoFactorSettingsRequest;
import com.mooc.onlinemooc.dto.TwoFactorVerifyRequest;
import com.mooc.onlinemooc.entity.User;

/**
 * Everything that happens around the credential: creating an account, trading
 * a password for a bearer token, the reset and verification links, and the
 * second factor.
 */
public interface AuthService {

    // Creates a STUDENT account, mails the verification link and signs the
    // new account in
    LoginResponse register(RegisterRequest request);

    // A correct password yields a token, or a challenge when the account has
    // two-factor authentication enabled
    LoginResponse login(
            LoginRequest request,
            String ipAddress,
            String userAgent);

    // Completes a two-factor sign-in and only then issues the token
    LoginResponse verifyTwoFactor(
            TwoFactorVerifyRequest request,
            String ipAddress,
            String userAgent);

    // Revokes the token that was presented
    void logout(String rawToken);

    // Answers the same way whether or not the address has an account
    void forgotPassword(ForgotPasswordRequest request);

    // Consumes the mailed token, stores the BCrypt hash of the new password
    // and revokes every open session of that account
    void resetPassword(ResetPasswordRequest request);

    void verifyEmail(String rawToken);

    User getCurrentUser(String requesterEmail);

    // Switching the second factor requires the current password
    void changeTwoFactor(
            String requesterEmail,
            boolean enabled,
            TwoFactorSettingsRequest request);
}
