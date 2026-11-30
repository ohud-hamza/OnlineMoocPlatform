package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.EmailVerificationRequest;
import com.mooc.onlinemooc.dto.ForgotPasswordRequest;
import com.mooc.onlinemooc.dto.LoginActivityResponse;
import com.mooc.onlinemooc.dto.LoginRequest;
import com.mooc.onlinemooc.dto.LoginResponse;
import com.mooc.onlinemooc.dto.RegisterRequest;
import com.mooc.onlinemooc.dto.ResetPasswordRequest;
import com.mooc.onlinemooc.dto.TwoFactorSettingsRequest;
import com.mooc.onlinemooc.dto.TwoFactorVerifyRequest;
import com.mooc.onlinemooc.dto.UserResponse;
import com.mooc.onlinemooc.service.AuthService;
import com.mooc.onlinemooc.service.LoginActivityService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final int MAX_USER_AGENT_LENGTH = 255;

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    private final LoginActivityService loginActivityService;

    public AuthController(
            AuthService authService,
            LoginActivityService loginActivityService) {

        this.authService = authService;
        this.loginActivityService = loginActivityService;
    }

    // Create an account, send the verification link and sign in
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse register(
            @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    // Trade an email and password for a bearer token
    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request,
            HttpServletRequest servletRequest) {

        return authService.login(
                request,
                clientIp(servletRequest),
                userAgent(servletRequest));
    }

    // Finish a sign-in that stopped at the second factor
    @PostMapping("/2fa/verify")
    public LoginResponse verifyTwoFactor(
            @RequestBody TwoFactorVerifyRequest request,
            HttpServletRequest servletRequest) {

        return authService.verifyTwoFactor(
                request,
                clientIp(servletRequest),
                userAgent(servletRequest));
    }

    // End the session the presented token belongs to
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false) String authorization) {
        authService.logout(bearerToken(authorization));
    }

    // The account behind the current token or Basic credentials
    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return UserResponse.from(
                authService.getCurrentUser(authentication.getName()));
    }

    // Start the reset flow; the answer does not reveal whether the address
    // has an account
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void forgotPassword(
            @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
    }

    // Finish the reset flow with the mailed, single use token
    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(
            @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
    }

    // Prove the mailbox the account was registered with
    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(
            @RequestBody EmailVerificationRequest request) {
        authService.verifyEmail(request.token());
    }

    // Require the mailed code on every future sign-in
    @PostMapping("/2fa/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enableTwoFactor(
            @RequestBody TwoFactorSettingsRequest request,
            Authentication authentication) {

        authService.changeTwoFactor(
                authentication.getName(),
                true,
                request);
    }

    // Stop requiring the mailed code
    @PostMapping("/2fa/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disableTwoFactor(
            @RequestBody TwoFactorSettingsRequest request,
            Authentication authentication) {

        authService.changeTwoFactor(
                authentication.getName(),
                false,
                request);
    }

    // The caller's own recent sign-in attempts
    @GetMapping("/login-activity")
    public List<LoginActivityResponse> getOwnLoginActivity(
            Authentication authentication) {

        Long userId = authService
                .getCurrentUser(authentication.getName())
                .getId();

        return LoginActivityResponse.from(
                loginActivityService.getRecentForUser(userId));
    }

    // Any account's recent sign-in attempts, administrators only
    @GetMapping("/login-activity/{userId}")
    public List<LoginActivityResponse> getLoginActivity(
            @PathVariable Long userId) {

        return LoginActivityResponse.from(
                loginActivityService.getRecentForUser(userId));
    }

    // The most recent attempts across every account, administrators only
    @GetMapping("/login-activity/overview")
    public List<LoginActivityResponse> getLoginActivityOverview() {
        return LoginActivityResponse.from(
                loginActivityService.getAllRecent());
    }

    private static String clientIp(HttpServletRequest request) {
        // Behind a proxy the hop in X-Forwarded-For is the real client
        String forwarded = request.getHeader("X-Forwarded-For");

        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }

    private static String userAgent(HttpServletRequest request) {
        String agent = request.getHeader(HttpHeaders.USER_AGENT);

        if (agent == null) {
            return null;
        }

        return agent.length() <= MAX_USER_AGENT_LENGTH
                ? agent
                : agent.substring(0, MAX_USER_AGENT_LENGTH);
    }

    private static String bearerToken(String authorization) {

        if (authorization == null
                || !authorization.regionMatches(
                        true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {

            return null;
        }

        return authorization.substring(BEARER_PREFIX.length()).trim();
    }
}
