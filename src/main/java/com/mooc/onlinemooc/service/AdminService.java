package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.InstructorCommissionUpdateRequest;
import com.mooc.onlinemooc.dto.InstructorSettingsUpdateRequest;
import com.mooc.onlinemooc.entity.InstructorSettings;
import com.mooc.onlinemooc.entity.LoginActivity;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * The administrative operations that reach across modules. Every method leaves
 * exactly one row in the audit trail, either its own or the one written by the
 * module that performs the change. The acting administrator is taken from the
 * security context, so callers never pass an identity.
 *
 * instructorId is the instructor's user id, the same identity the payout
 * module uses for InstructorPayout.instructor.
 */
public interface AdminService {

    // The account directory: a page of live accounts, filtered by status, by
    // role and by the range of registration dates. A null filter is not
    // applied, and the two dates are inclusive whole days
    Page<User> searchUsers(
            UserStatus status,
            UserRole role,
            LocalDate registeredFrom,
            LocalDate registeredTo,
            Pageable pageable);

    // Blocks the sign-in and ends every open session of the account
    User disableUser(Long userId);

    // Restores a disabled account
    User enableUser(Long userId);

    // Every recorded sign-in attempt of one account
    List<LoginActivity> getLoginHistory(Long userId);

    // The settings row, created with the defaults on first access
    InstructorSettings getInstructorSettings(Long instructorId);

    // Partial update: an omitted field is left as it is
    InstructorSettings updateInstructorSettings(
            Long instructorId,
            InstructorSettingsUpdateRequest request);

    // The share of a sale the platform keeps, in percent
    InstructorSettings updateInstructorCommission(
            Long instructorId,
            InstructorCommissionUpdateRequest request);
}
