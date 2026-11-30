package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorAvailability;
import com.mooc.onlinemooc.entity.InstructorCertification;
import com.mooc.onlinemooc.entity.InstructorEducation;
import com.mooc.onlinemooc.entity.InstructorExperience;
import com.mooc.onlinemooc.entity.InstructorProfile;
import com.mooc.onlinemooc.entity.InstructorProfileChangeRequest;
import com.mooc.onlinemooc.entity.InstructorSocialLink;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.InstructorAvailabilityRepository;
import com.mooc.onlinemooc.repository.InstructorCertificationRepository;
import com.mooc.onlinemooc.repository.InstructorEducationRepository;
import com.mooc.onlinemooc.repository.InstructorExperienceRepository;
import com.mooc.onlinemooc.repository.InstructorProfileChangeRequestRepository;
import com.mooc.onlinemooc.repository.InstructorProfileRepository;
import com.mooc.onlinemooc.repository.InstructorSocialLinkRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.FileStorageService;
import com.mooc.onlinemooc.service.InstructorProfileService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class InstructorProfileServiceImpl
        implements InstructorProfileService {

    private static final Logger log =
            LoggerFactory.getLogger(InstructorProfileServiceImpl.class);

    private static final String PICTURE_CATEGORY = "pictures";

    private static final String DOCUMENT_CATEGORY = "documents";

    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorExperienceRepository experienceRepository;
    private final InstructorEducationRepository educationRepository;
    private final InstructorCertificationRepository certificationRepository;
    private final InstructorAvailabilityRepository availabilityRepository;
    private final InstructorSocialLinkRepository socialLinkRepository;
    private final InstructorProfileChangeRequestRepository
            changeRequestRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public InstructorProfileServiceImpl(
            InstructorProfileRepository instructorProfileRepository,
            InstructorExperienceRepository experienceRepository,
            InstructorEducationRepository educationRepository,
            InstructorCertificationRepository certificationRepository,
            InstructorAvailabilityRepository availabilityRepository,
            InstructorSocialLinkRepository socialLinkRepository,
            InstructorProfileChangeRequestRepository
                    changeRequestRepository,
            FileStorageService fileStorageService,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.instructorProfileRepository = instructorProfileRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
        this.certificationRepository = certificationRepository;
        this.availabilityRepository = availabilityRepository;
        this.socialLinkRepository = socialLinkRepository;
        this.changeRequestRepository = changeRequestRepository;
        this.fileStorageService = fileStorageService;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorProfile getProfile(Long profileId) {
        return instructorProfileRepository.findById(profileId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor profile not found: "
                                        + profileId));
    }

    @Override
    public InstructorProfile updateProfile(
            Long profileId,
            InstructorProfile update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        // The sensitive attributes are not editable here, they only change
        // through a change request
        String previousHeadline = profile.getHeadline();

        if (update.getHeadline() != null) {
            profile.setHeadline(update.getHeadline().trim());
        }

        if (update.getExpertise() != null) {
            profile.setExpertise(update.getExpertise().trim());
        }

        InstructorProfile savedProfile =
                instructorProfileRepository.save(profile);

        auditLogService.record(
                "INSTRUCTOR_PROFILE_UPDATED",
                "InstructorProfile",
                profileId,
                "headline \"" + previousHeadline + "\" -> \""
                        + savedProfile.getHeadline() + "\"");

        return savedProfile;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorExperience> getExperiences(Long profileId) {
        getProfile(profileId);

        return experienceRepository
                .findByInstructorProfileIdOrderByStartDateDesc(profileId);
    }

    @Override
    public InstructorExperience addExperience(
            Long profileId,
            InstructorExperience experience) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        experience.setId(null);
        experience.setInstructorProfile(profile);

        return experienceRepository.save(experience);
    }

    @Override
    public InstructorExperience updateExperience(
            Long profileId,
            Long experienceId,
            InstructorExperience update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        InstructorExperience existing =
                getExperience(profileId, experienceId);

        // A field the caller left out is not a request to clear it
        if (update.getJobTitle() != null) {
            existing.setJobTitle(update.getJobTitle().trim());
        }

        if (update.getOrganization() != null) {
            existing.setOrganization(update.getOrganization().trim());
        }

        if (update.getDescription() != null) {
            existing.setDescription(update.getDescription());
        }

        if (update.getStartDate() != null) {
            existing.setStartDate(update.getStartDate());
        }

        if (update.getEndDate() != null) {
            existing.setEndDate(update.getEndDate());
        }

        return experienceRepository.save(existing);
    }

    @Override
    public void deleteExperience(Long profileId, Long experienceId) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        experienceRepository.delete(getExperience(profileId, experienceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorEducation> getEducations(Long profileId) {
        getProfile(profileId);

        return educationRepository
                .findByInstructorProfileIdOrderByStartDateDesc(profileId);
    }

    @Override
    public InstructorEducation addEducation(
            Long profileId,
            InstructorEducation education) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        education.setId(null);
        education.setInstructorProfile(profile);

        return educationRepository.save(education);
    }

    @Override
    public InstructorEducation updateEducation(
            Long profileId,
            Long educationId,
            InstructorEducation update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        InstructorEducation existing =
                getEducation(profileId, educationId);

        if (update.getInstitution() != null) {
            existing.setInstitution(update.getInstitution().trim());
        }

        if (update.getDegree() != null) {
            existing.setDegree(update.getDegree().trim());
        }

        if (update.getFieldOfStudy() != null) {
            existing.setFieldOfStudy(update.getFieldOfStudy().trim());
        }

        if (update.getStartDate() != null) {
            existing.setStartDate(update.getStartDate());
        }

        if (update.getEndDate() != null) {
            existing.setEndDate(update.getEndDate());
        }

        return educationRepository.save(existing);
    }

    @Override
    public void deleteEducation(Long profileId, Long educationId) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        educationRepository.delete(getEducation(profileId, educationId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorCertification> getCertifications(
            Long profileId) {
        getProfile(profileId);

        return certificationRepository
                .findByInstructorProfileIdOrderByIssueDateDesc(profileId);
    }

    @Override
    public InstructorCertification addCertification(
            Long profileId,
            InstructorCertification certification) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        certification.setId(null);
        certification.setInstructorProfile(profile);

        return certificationRepository.save(certification);
    }

    @Override
    public InstructorCertification updateCertification(
            Long profileId,
            Long certificationId,
            InstructorCertification update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        InstructorCertification existing =
                getCertification(profileId, certificationId);

        if (update.getName() != null) {
            existing.setName(update.getName().trim());
        }

        if (update.getIssuingOrganization() != null) {
            existing.setIssuingOrganization(
                    update.getIssuingOrganization().trim());
        }

        if (update.getIssueDate() != null) {
            existing.setIssueDate(update.getIssueDate());
        }

        if (update.getExpiryDate() != null) {
            existing.setExpiryDate(update.getExpiryDate());
        }

        if (update.getCredentialUrl() != null) {
            existing.setCredentialUrl(update.getCredentialUrl().trim());
        }

        return certificationRepository.save(existing);
    }

    @Override
    public void deleteCertification(
            Long profileId,
            Long certificationId) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        certificationRepository.delete(
                getCertification(profileId, certificationId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorAvailability> getAvailabilities(
            Long profileId) {
        getProfile(profileId);

        // The day of week is stored by name, sorting in the query would put
        // Friday before Monday
        return availabilityRepository.findByInstructorProfileId(profileId)
                .stream()
                .sorted(Comparator
                        .comparing(InstructorAvailability::getDayOfWeek)
                        .thenComparing(
                                InstructorAvailability::getStartTime))
                .toList();
    }

    @Override
    public InstructorAvailability addAvailability(
            Long profileId,
            InstructorAvailability availability) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        availability.setId(null);
        availability.setInstructorProfile(profile);

        return availabilityRepository.save(availability);
    }

    @Override
    public InstructorAvailability updateAvailability(
            Long profileId,
            Long availabilityId,
            InstructorAvailability update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        InstructorAvailability existing =
                getAvailability(profileId, availabilityId);

        if (update.getDayOfWeek() != null) {
            existing.setDayOfWeek(update.getDayOfWeek());
        }

        if (update.getStartTime() != null) {
            existing.setStartTime(update.getStartTime());
        }

        if (update.getEndTime() != null) {
            existing.setEndTime(update.getEndTime());
        }

        if (update.getTimezone() != null) {
            existing.setTimezone(update.getTimezone().trim());
        }

        return availabilityRepository.save(existing);
    }

    @Override
    public void deleteAvailability(
            Long profileId,
            Long availabilityId) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        availabilityRepository.delete(
                getAvailability(profileId, availabilityId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorSocialLink> getSocialLinks(Long profileId) {
        getProfile(profileId);

        return socialLinkRepository.findByInstructorProfileId(profileId);
    }

    @Override
    public InstructorSocialLink addSocialLink(
            Long profileId,
            InstructorSocialLink socialLink) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        socialLink.setId(null);
        socialLink.setInstructorProfile(profile);

        return socialLinkRepository.save(socialLink);
    }

    @Override
    public InstructorSocialLink updateSocialLink(
            Long profileId,
            Long socialLinkId,
            InstructorSocialLink update) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        InstructorSocialLink existing =
                getSocialLink(profileId, socialLinkId);

        if (update.getPlatform() != null) {
            existing.setPlatform(update.getPlatform().trim());
        }

        if (update.getUrl() != null) {
            existing.setUrl(update.getUrl().trim());
        }

        return socialLinkRepository.save(existing);
    }

    @Override
    public void deleteSocialLink(Long profileId, Long socialLinkId) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        socialLinkRepository.delete(getSocialLink(profileId, socialLinkId));
    }

    @Override
    public String uploadProfilePicture(
            Long profileId,
            MultipartFile file) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        String storedPath =
                fileStorageService.store(file, PICTURE_CATEGORY);

        auditLogService.record(
                "INSTRUCTOR_PROFILE_PICTURE_UPLOADED",
                "InstructorProfile",
                profileId,
                "file=" + storedPath);

        return storedPath;
    }

    @Override
    public String uploadQualificationDocument(
            Long profileId,
            MultipartFile file) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        String storedPath =
                fileStorageService.store(file, DOCUMENT_CATEGORY);

        auditLogService.record(
                "INSTRUCTOR_QUALIFICATION_DOCUMENT_UPLOADED",
                "InstructorProfile",
                profileId,
                "file=" + storedPath);

        return storedPath;
    }

    @Override
    public InstructorProfileChangeRequest requestProfileChange(
            Long profileId,
            InstructorProfileChangeRequest request) {
        InstructorProfile profile = getProfile(profileId);
        requireOwnerOrAdmin(profile);

        boolean alreadyPending = changeRequestRepository
                .existsByInstructorProfileIdAndStatus(
                        profileId, InstructorApprovalStatus.PENDING);

        if (alreadyPending) {
            throw new ConflictException(
                    "Instructor profile " + profileId
                            + " already has a pending change request");
        }

        // A request that changes nothing would be approved as a no-op
        if (pendingFields(request).isEmpty()) {
            throw new IllegalArgumentException(
                    "A profile change request must change at least one "
                            + "attribute");
        }

        request.setId(null);
        request.setInstructorProfile(profile);
        request.setRequestedBy(currentActor());
        request.setStatus(InstructorApprovalStatus.PENDING);
        request.setRejectionReason(null);
        request.setReviewedAt(null);
        request.setReviewedBy(null);

        InstructorProfileChangeRequest savedRequest =
                changeRequestRepository.save(request);

        auditLogService.record(
                "INSTRUCTOR_PROFILE_CHANGE_REQUESTED",
                "InstructorProfile",
                profileId,
                "request=" + savedRequest.getId()
                        + ", fields=" + changedFields(savedRequest));

        return savedRequest;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorProfileChangeRequest> getProfileChanges(
            Long profileId) {
        getProfile(profileId);

        return changeRequestRepository
                .findByInstructorProfileIdOrderBySubmittedAtDesc(
                        profileId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorProfileChangeRequest> getPendingProfileChanges() {
        return changeRequestRepository.findByStatusOrderBySubmittedAtAsc(
                InstructorApprovalStatus.PENDING);
    }

    @Override
    public InstructorProfileChangeRequest approveProfileChange(
            Long requestId) {
        InstructorProfileChangeRequest request =
                getChangeRequest(requestId);

        if (request.getStatus() != InstructorApprovalStatus.PENDING) {
            throw new ConflictException(
                    "Instructor profile change request " + requestId
                            + " is already " + request.getStatus());
        }

        InstructorProfile profile = request.getInstructorProfile();

        // A null pending value leaves the current attribute untouched
        if (request.getPendingBiography() != null) {
            profile.setBiography(request.getPendingBiography());
        }

        if (request.getPendingQualifications() != null) {
            profile.setQualifications(request.getPendingQualifications());
        }

        if (request.getPendingProfilePictureUrl() != null) {
            profile.setProfilePictureUrl(
                    request.getPendingProfilePictureUrl());
        }

        if (request.getPendingQualificationDocumentUrl() != null) {
            profile.setQualificationDocumentUrl(
                    request.getPendingQualificationDocumentUrl());
        }

        User reviewer = currentActor();

        request.setStatus(InstructorApprovalStatus.APPROVED);
        request.setRejectionReason(null);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(reviewer);

        instructorProfileRepository.save(profile);
        changeRequestRepository.save(request);

        auditLogService.record(
                "INSTRUCTOR_PROFILE_CHANGE_APPROVED",
                "InstructorProfile",
                profile.getId(),
                "request=" + requestId
                        + ", fields=" + changedFields(request)
                        + ", reviewedBy="
                        + (reviewer == null ? null : reviewer.getId()));

        return request;
    }

    @Override
    public InstructorProfileChangeRequest rejectProfileChange(
            Long requestId,
            String reason) {
        InstructorProfileChangeRequest request =
                getChangeRequest(requestId);

        if (request.getStatus() != InstructorApprovalStatus.PENDING) {
            throw new ConflictException(
                    "Instructor profile change request " + requestId
                            + " is already " + request.getStatus());
        }

        User reviewer = currentActor();

        request.setStatus(InstructorApprovalStatus.REJECTED);
        request.setRejectionReason(reason);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(reviewer);
        changeRequestRepository.save(request);

        auditLogService.record(
                "INSTRUCTOR_PROFILE_CHANGE_REJECTED",
                "InstructorProfile",
                request.getInstructorProfile().getId(),
                "request=" + requestId
                        + ", reviewedBy="
                        + (reviewer == null ? null : reviewer.getId()));

        return request;
    }

    private InstructorExperience getExperience(
            Long profileId,
            Long experienceId) {
        InstructorExperience experience = experienceRepository
                .findById(experienceId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor experience not found: "
                                        + experienceId));

        if (!experience.getInstructorProfile().getId()
                .equals(profileId)) {
            throw new NotFoundException(
                    "Instructor experience not found: " + experienceId);
        }

        return experience;
    }

    private InstructorEducation getEducation(
            Long profileId,
            Long educationId) {
        InstructorEducation education = educationRepository
                .findById(educationId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor education not found: "
                                        + educationId));

        if (!education.getInstructorProfile().getId()
                .equals(profileId)) {
            throw new NotFoundException(
                    "Instructor education not found: " + educationId);
        }

        return education;
    }

    private InstructorCertification getCertification(
            Long profileId,
            Long certificationId) {
        InstructorCertification certification = certificationRepository
                .findById(certificationId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor certification not found: "
                                        + certificationId));

        if (!certification.getInstructorProfile().getId()
                .equals(profileId)) {
            throw new NotFoundException(
                    "Instructor certification not found: "
                            + certificationId);
        }

        return certification;
    }

    private InstructorAvailability getAvailability(
            Long profileId,
            Long availabilityId) {
        InstructorAvailability availability = availabilityRepository
                .findById(availabilityId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor availability not found: "
                                        + availabilityId));

        if (!availability.getInstructorProfile().getId()
                .equals(profileId)) {
            throw new NotFoundException(
                    "Instructor availability not found: "
                            + availabilityId);
        }

        return availability;
    }

    private InstructorSocialLink getSocialLink(
            Long profileId,
            Long socialLinkId) {
        InstructorSocialLink socialLink = socialLinkRepository
                .findById(socialLinkId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor social link not found: "
                                        + socialLinkId));

        if (!socialLink.getInstructorProfile().getId()
                .equals(profileId)) {
            throw new NotFoundException(
                    "Instructor social link not found: " + socialLinkId);
        }

        return socialLink;
    }

    private InstructorProfileChangeRequest getChangeRequest(Long requestId) {
        return changeRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor profile change request not "
                                        + "found: " + requestId));
    }

    private String changedFields(
            InstructorProfileChangeRequest request) {
        return describeFields(pendingFields(request));
    }

    private List<String> pendingFields(
            InstructorProfileChangeRequest request) {
        List<String> fields = new ArrayList<>();

        if (request.getPendingBiography() != null) {
            fields.add("biography");
        }

        if (request.getPendingQualifications() != null) {
            fields.add("qualifications");
        }

        if (request.getPendingProfilePictureUrl() != null) {
            fields.add("profilePictureUrl");
        }

        if (request.getPendingQualificationDocumentUrl() != null) {
            fields.add("qualificationDocumentUrl");
        }

        return fields;
    }

    private String describeFields(List<String> fields) {
        return fields.isEmpty() ? "none" : String.join(",", fields);
    }

    // A profile is maintained by its owner, an administrator may step in
    private void requireOwnerOrAdmin(InstructorProfile profile) {
        User actor = currentActor();

        if (actor == null) {
            throw new AccessDeniedException(
                    "An authenticated account is required");
        }

        if (actor.getRole() == UserRole.ADMIN) {
            return;
        }

        if (profile.getUser() == null
                || !profile.getUser().getId().equals(actor.getId())) {
            throw new AccessDeniedException(
                    "This instructor profile belongs to another account");
        }
    }

    // The acting account comes from the security context, so no caller has to
    // pass it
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
                            + "principal {}", email);
                    return null;
                });
    }
}
