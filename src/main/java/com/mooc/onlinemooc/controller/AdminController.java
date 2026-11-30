package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.InstructorCommissionUpdateRequest;
import com.mooc.onlinemooc.dto.InstructorSettingsResponse;
import com.mooc.onlinemooc.dto.InstructorSettingsUpdateRequest;
import com.mooc.onlinemooc.dto.LoginActivityResponse;
import com.mooc.onlinemooc.dto.UserResponse;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.service.AdminService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * The administrative surface. The whole path is restricted to the ADMIN role
 * in SecurityConfig, so no endpoint here repeats that check.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // The account directory: a page of live accounts, filtered by status, by
    // role and by the range of registration dates; every filter is optional
    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getUsers(
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate registeredFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate registeredTo,
            @PageableDefault(size = 20, sort = "id",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
                adminService.searchUsers(
                                status,
                                role,
                                registeredFrom,
                                registeredTo,
                                pageable)
                        .map(UserResponse::from));
    }

    // Block the sign-in of an account and end its open sessions
    @PostMapping("/users/{userId}/disable")
    public ResponseEntity<UserResponse> disableUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                UserResponse.from(adminService.disableUser(userId)));
    }

    // Let a disabled account sign in again
    @PostMapping("/users/{userId}/enable")
    public ResponseEntity<UserResponse> enableUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                UserResponse.from(adminService.enableUser(userId)));
    }

    // Every recorded sign-in attempt of one account
    @GetMapping("/users/{userId}/login-history")
    public ResponseEntity<List<LoginActivityResponse>> getLoginHistory(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                LoginActivityResponse.from(
                        adminService.getLoginHistory(userId)));
    }

    // The settings of an instructor account
    @GetMapping("/instructors/{instructorId}/settings")
    public ResponseEntity<InstructorSettingsResponse> getInstructorSettings(
            @PathVariable Long instructorId) {

        return ResponseEntity.ok(
                InstructorSettingsResponse.from(
                        adminService.getInstructorSettings(instructorId),
                        instructorId));
    }

    // Update the non-financial settings of an instructor account
    @PutMapping("/instructors/{instructorId}/settings")
    public ResponseEntity<InstructorSettingsResponse> updateInstructorSettings(
            @PathVariable Long instructorId,
            @RequestBody InstructorSettingsUpdateRequest request) {

        return ResponseEntity.ok(
                InstructorSettingsResponse.from(
                        adminService.updateInstructorSettings(
                                instructorId,
                                request),
                        instructorId));
    }

    // Set the share of a sale the platform keeps
    @PutMapping("/instructors/{instructorId}/commission")
    public ResponseEntity<InstructorSettingsResponse> updateInstructorCommission(
            @PathVariable Long instructorId,
            @RequestBody InstructorCommissionUpdateRequest request) {

        return ResponseEntity.ok(
                InstructorSettingsResponse.from(
                        adminService.updateInstructorCommission(
                                instructorId,
                                request),
                        instructorId));
    }
}
