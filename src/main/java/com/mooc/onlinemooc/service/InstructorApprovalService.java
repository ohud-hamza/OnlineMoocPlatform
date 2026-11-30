package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.InstructorApprovalHistory;
import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorProfile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InstructorApprovalService {

    InstructorProfile submitApplication(InstructorProfile application);

    // A null status lists every application, the page and size are clamped
    // inside the implementation
    Page<InstructorProfile> getApplications(
            InstructorApprovalStatus status,
            Pageable pageable);

    InstructorProfile getApplicationById(Long id);

    List<InstructorProfile> getApplicationsByStatus(
            InstructorApprovalStatus status);

    // The reviewer is resolved from the security context inside the
    // implementation, so callers only supply the decision note
    InstructorProfile approveApplication(Long id, String notes);

    InstructorProfile rejectApplication(Long id, String notes);

    List<InstructorApprovalHistory> getApprovalHistory(Long applicationId);

    // The applicant comes from the security context, so no account is passed
    InstructorProfile applyForInstructor();

    List<InstructorProfile> getPendingApplications();

    InstructorProfile approveInstructor(Long profileId);

    InstructorProfile rejectInstructor(Long profileId, String reason);

    InstructorProfile resubmitApplication(Long profileId);
}
