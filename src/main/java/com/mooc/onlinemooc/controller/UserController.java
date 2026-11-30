package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.UserPasswordChangeRequest;
import com.mooc.onlinemooc.dto.UserPasswordResetRequest;
import com.mooc.onlinemooc.dto.UserResponse;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(
                UserResponse.from(userService.getAllUsers()));
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                UserResponse.from(userService.getUserById(id)));
    }

    // Update a user
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(
                UserResponse.from(userService.updateUser(id, request)));
    }

    // Change a user's own password
    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @RequestBody UserPasswordChangeRequest request,
            Authentication authentication) {
        userService.changePassword(
                id,
                authentication.getName(),
                request);

        return ResponseEntity.noContent().build();
    }

    // Reset a user's password as an administrator
    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(
            @PathVariable Long id,
            @RequestBody UserPasswordResetRequest request,
            Authentication authentication) {
        userService.resetPassword(
                id,
                authentication.getName(),
                request);

        return ResponseEntity.noContent().build();
    }

    // Disable an account without deleting it
    @PostMapping("/{id}/disable")
    public ResponseEntity<UserResponse> disableUser(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                UserResponse.from(userService.disableUser(
                        id,
                        authentication.getName())));
    }

    // Restore a disabled account
    @PostMapping("/{id}/enable")
    public ResponseEntity<UserResponse> enableUser(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                UserResponse.from(userService.enableUser(
                        id,
                        authentication.getName())));
    }

    // Delete a user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
