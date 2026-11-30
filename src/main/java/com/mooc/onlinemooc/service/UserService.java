package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.UserPasswordChangeRequest;
import com.mooc.onlinemooc.dto.UserPasswordResetRequest;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.entity.User;

import java.util.List;

public interface UserService {

    User getUserById(Long id);

    List<User> getAllUsers();

    // Only the profile fields on the request record can change; role,
    // status, passwordHash and deleted are out of the caller's reach
    User updateUser(Long id, UserUpdateRequest request);

    // Only the owner of the account may change the password, and only with
    // the current one; requesterEmail identifies the caller
    void changePassword(
            Long id,
            String requesterEmail,
            UserPasswordChangeRequest request);

    // Administrator recovery path: no current password, but the role check
    // happens before the service is reached; requesterEmail is only audited
    void resetPassword(
            Long id,
            String requesterEmail,
            UserPasswordResetRequest request);

    // Soft delete: the row is flagged instead of removed. Refused for the
    // last remaining administrator
    void deleteUser(Long id);

    // Blocks the sign-in without removing the row and ends every open
    // session of the account; refused for the last active administrator
    User disableUser(Long id, String requesterEmail);

    // Reverses disableUser, the account comes back as ACTIVE
    User enableUser(Long id, String requesterEmail);
}
