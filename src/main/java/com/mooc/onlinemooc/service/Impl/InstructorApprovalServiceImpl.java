package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.InstructorApprovalHistory;
import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorProfile;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.InstructorApprovalHistoryRepository;
import com.mooc.onlinemooc.repository.InstructorProfileRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.InstructorApprovalService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InstructorApprovalServiceImpl
        implements InstructorApprovalService {

    private static final Logger log =
            LoggerFactory.getLogger(InstructorApprovalServiceImpl.class);

    private static final int DEFAULT_PAGE_SIZE = 20;

    private static final int MAX_PAGE_SIZE = 100;

    private static final Sort DEFAULT_SORT =
            Sort.by(Sort.Direction.DESC, "id");

    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorApprovalHistoryRepository
            instructorApprovalHistoryRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public InstructorApprovalServiceImpl(
            InstructorProfileRepository instructorProfileRepository,
            InstructorApprovalHistoryRepository
                    instructorApprovalHistoryRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorApprovalHistoryRepository =
                instructorApprovalHistoryRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorProfile getApplicationById(Long id) {
        return instructorProfileRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor application not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InstructorProfile> getApplications(
            InstructorApprovalStatus status,
            Pageable pageable) {
        Pageable resolvedPageable = resolvePageable(pageable);

        if (status == null) {
            return instructorProfileRepository.findAll(resolvedPageable);
        }

        return instructorProfileRepository
                .findByApprovalStatus(status, resolvedPageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorProfile> getApplicationsByStatus(
            InstructorApprovalStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "status must not be null");
        }

        return instructorProfileRepository
                .findByApprovalStatusOrderByReviewedAtDesc(status);
    }

    @Override
    public InstructorProfile submitApplication(
            InstructorProfile application) {
        User applicant = application.getUser();

        if (applicant == null || applicant.getId() == null) {
            throw new IllegalArgumentException(
                    "user id must be supplied");
        }

        Long applicantId = applicant.getId();

        if (!userRepository.existsById(applicantId)) {
            throw new NotFoundException(
                    "User not found: " + applicantId);
        }

        InstructorProfile existingApplication = instructorProfileRepository
                .findByUserId(applicantId)
                .orElse(null);

        // A rejected applicant may apply again; any other state is final
        if (existingApplication != null) {
            if (existingApplication.getApprovalStatus()
                    != InstructorApprovalStatus.REJECTED) {
                throw new ConflictException(
                        "Instructor application for user "
                                + applicantId
                                + " is already "
                                + existingApplication.getApprovalStatus());
            }

            // A field the caller left out is not a request to clear it
            if (application.getBiography() != null) {
                existingApplication.setBiography(
                        application.getBiography());
            }

            if (application.getExpertise() != null) {
                existingApplication.setExpertise(
                        application.getExpertise());
            }

            if (application.getQualifications() != null) {
                existingApplication.setQualifications(
                        application.getQualifications());
            }

            return reopenApplication(existingApplication);
        }

        // The lifecycle state is owned by the server, never by the payload;
        // submittedAt is stamped by the entity's @PrePersist callback
        application.setApprovalStatus(InstructorApprovalStatus.PENDING);
        application.setResubmittedAt(null);
        application.setRejectionReason(null);
        application.setReviewedAt(null);
        application.setReviewedBy(null);

        InstructorProfile savedApplication =
                instructorProfileRepository.save(application);

        auditLogService.record(
                "INSTRUCTOR_APPLICATION_SUBMITTED",
                "InstructorProfile",
                savedApplication.getId(),
                "user=" + applicantId
                        + ", status=" + savedApplication.getApprovalStatus()
                        + ", submittedAt="
                        + savedApplication.getSubmittedAt());

        return savedApplication;
    }

    @Override
    public InstructorProfile approveApplication(Long id, String notes) {
        return decide(
                id,
                InstructorApprovalStatus.APPROVED,
                notes);
    }

    @Override
    public InstructorProfile rejectApplication(Long id, String notes) {
        return decide(
                id,
                InstructorApprovalStatus.REJECTED,
                notes);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorApprovalHistory> getApprovalHistory(
            Long applicationId) {
        // A missing application is a 404, not an empty history
        getApplicationById(applicationId);

        return instructorApprovalHistoryRepository
                .findByInstructorProfileIdOrderByCreatedAtDesc(
                        applicationId);
    }

    @Override
    public InstructorProfile applyForInstructor() {
        User applicant = currentActor();

        if (applicant == null) {
            throw new IllegalStateException(
                    "No authenticated user to apply with");
        }

        InstructorProfile application = new InstructorProfile();
        application.setUser(applicant);

        return submitApplication(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorProfile> getPendingApplications() {
        return instructorProfileRepository
                .findByApprovalStatusOrderBySubmittedAtAsc(
                        InstructorApprovalStatus.PENDING);
    }

    @Override
    public InstructorProfile approveInstructor(Long profileId) {
        return approveApplication(profileId, null);
    }

    @Override
    public InstructorProfile rejectInstructor(
            Long profileId,
            String reason) {
        return rejectApplication(profileId, reason);
    }

    @Override
    public InstructorProfile resubmitApplication(Long profileId) {
        InstructorProfile application = getApplicationById(profileId);

        if (application.getApprovalStatus()
                != InstructorApprovalStatus.REJECTED) {
            throw new ConflictException(
                    "Only a rejected instructor application can be "
                            + "resubmitted, " + profileId + " is "
                            + application.getApprovalStatus());
        }

        return reopenApplication(application);
    }

    // An out-of-range page or an oversized page is clamped, not rejected
    private Pageable resolvePageable(Pageable pageable) {

        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, DEFAULT_SORT);
        }

        int page = Math.max(pageable.getPageNumber(), 0);

        int size = Math.min(
                Math.max(pageable.getPageSize(), 1),
                MAX_PAGE_SIZE);

        Sort sort = pageable.getSort().isSorted()
                ? pageable.getSort()
                : DEFAULT_SORT;

        return PageRequest.of(page, size, sort);
    }

    // The callback only runs on insert, so a reopened application is stamped
    // here instead; a profile written before submittedAt existed gets its
    // first known time when it is reopened
    private InstructorProfile reopenApplication(
            InstructorProfile application) {
        application.setApprovalStatus(InstructorApprovalStatus.PENDING);

        if (application.getSubmittedAt() == null) {
            application.setSubmittedAt(LocalDateTime.now());
        }

        application.setResubmittedAt(LocalDateTime.now());
        application.setRejectionReason(null);
        application.setReviewedAt(null);
        application.setReviewedBy(null);

        InstructorProfile savedApplication =
                instructorProfileRepository.save(application);

        auditLogService.record(
                "INSTRUCTOR_APPLICATION_RESUBMITTED",
                "InstructorProfile",
                savedApplication.getId(),
                "user=" + savedApplication.getUser().getId()
                        + ", status " + InstructorApprovalStatus.REJECTED
                        + " -> " + InstructorApprovalStatus.PENDING
                        + ", resubmittedAt="
                        + savedApplication.getResubmittedAt());

        return savedApplication;
    }

    private InstructorProfile decide(
            Long id,
            InstructorApprovalStatus decision,
            String notes) {
        InstructorProfile application = getApplicationById(id);

        InstructorApprovalStatus previousStatus =
                application.getApprovalStatus();

        if (previousStatus != InstructorApprovalStatus.PENDING) {
            throw new ConflictException(
                    "Instructor application " + id
                            + " is already " + previousStatus);
        }

        User reviewer = currentActor();
        Long applicantId = application.getUser().getId();

        application.setApprovalStatus(decision);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(reviewer);

        // A rejection carries the decision note as its reason, an approval
        // clears the reason left by an earlier rejection
        application.setRejectionReason(
                decision == InstructorApprovalStatus.REJECTED
                        ? notes
                        : null);

        InstructorProfile savedApplication =
                instructorProfileRepository.save(application);

        // Approval is what turns an applicant into an instructor
        if (decision == InstructorApprovalStatus.APPROVED) {
            promoteToInstructor(savedApplication.getUser());
        }

        InstructorApprovalHistory history = new InstructorApprovalHistory();

        history.setInstructorProfile(savedApplication);
        history.setFromStatus(previousStatus);
        history.setToStatus(decision);
        history.setReviewedBy(reviewer);
        history.setNotes(notes);

        instructorApprovalHistoryRepository.save(history);

        auditLogService.record(
                decision == InstructorApprovalStatus.APPROVED
                        ? "INSTRUCTOR_APPLICATION_APPROVED"
                        : "INSTRUCTOR_APPLICATION_REJECTED",
                "InstructorProfile",
                savedApplication.getId(),
                "user=" + applicantId
                        + ", status " + previousStatus
                        + " -> " + decision
                        + ", reviewedBy="
                        + (reviewer == null ? null : reviewer.getId()));

        return savedApplication;
    }

    // An administrator never loses the role by approving an application
    private void promoteToInstructor(User applicant) {

        if (applicant.getRole() == UserRole.ADMIN
                || applicant.getRole() == UserRole.INSTRUCTOR) {
            return;
        }

        applicant.setRole(UserRole.INSTRUCTOR);

        userRepository.save(applicant);
    }

    // The reviewing account comes from the security context, so no caller has
    // to pass it; a call without a principal records the decision without a
    // reviewer
    private User currentActor() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    log.warn("No user matches the authenticated "
                            + "principal {}, recording the decision "
                            + "without a reviewer", email);
                    return null;
                });
    }
}
