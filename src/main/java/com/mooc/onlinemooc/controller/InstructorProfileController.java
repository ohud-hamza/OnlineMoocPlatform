package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.InstructorAvailability;
import com.mooc.onlinemooc.entity.InstructorCertification;
import com.mooc.onlinemooc.entity.InstructorEducation;
import com.mooc.onlinemooc.entity.InstructorExperience;
import com.mooc.onlinemooc.entity.InstructorProfile;
import com.mooc.onlinemooc.entity.InstructorProfileChangeRequest;
import com.mooc.onlinemooc.entity.InstructorSocialLink;
import com.mooc.onlinemooc.service.InstructorProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/instructor-profiles")
public class InstructorProfileController {

    private final InstructorProfileService instructorProfileService;

    public InstructorProfileController(
            InstructorProfileService instructorProfileService) {
        this.instructorProfileService = instructorProfileService;
    }

    // Get an instructor profile
    @GetMapping("/{profileId}")
    public ResponseEntity<InstructorProfile> getProfile(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getProfile(profileId));
    }

    // Update the non-sensitive attributes of an instructor profile
    @PutMapping("/{profileId}")
    public ResponseEntity<InstructorProfile> updateProfile(
            @PathVariable Long profileId,
            @RequestBody InstructorProfile update) {
        return ResponseEntity.ok(
                instructorProfileService.updateProfile(profileId, update));
    }

    // Get the work experience of an instructor
    @GetMapping("/{profileId}/experiences")
    public ResponseEntity<List<InstructorExperience>> getExperiences(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getExperiences(profileId));
    }

    // Add a work experience entry
    @PostMapping("/{profileId}/experiences")
    public ResponseEntity<InstructorExperience> addExperience(
            @PathVariable Long profileId,
            @RequestBody InstructorExperience experience) {
        InstructorExperience createdExperience =
                instructorProfileService.addExperience(
                        profileId, experience);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdExperience);
    }

    // Update a work experience entry
    @PutMapping("/{profileId}/experiences/{experienceId}")
    public ResponseEntity<InstructorExperience> updateExperience(
            @PathVariable Long profileId,
            @PathVariable Long experienceId,
            @RequestBody InstructorExperience update) {
        return ResponseEntity.ok(
                instructorProfileService.updateExperience(
                        profileId, experienceId, update));
    }

    // Delete a work experience entry
    @DeleteMapping("/{profileId}/experiences/{experienceId}")
    public ResponseEntity<Void> deleteExperience(
            @PathVariable Long profileId,
            @PathVariable Long experienceId) {
        instructorProfileService.deleteExperience(
                profileId, experienceId);

        return ResponseEntity.noContent().build();
    }

    // Get the education history of an instructor
    @GetMapping("/{profileId}/educations")
    public ResponseEntity<List<InstructorEducation>> getEducations(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getEducations(profileId));
    }

    // Add an education entry
    @PostMapping("/{profileId}/educations")
    public ResponseEntity<InstructorEducation> addEducation(
            @PathVariable Long profileId,
            @RequestBody InstructorEducation education) {
        InstructorEducation createdEducation =
                instructorProfileService.addEducation(
                        profileId, education);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdEducation);
    }

    // Update an education entry
    @PutMapping("/{profileId}/educations/{educationId}")
    public ResponseEntity<InstructorEducation> updateEducation(
            @PathVariable Long profileId,
            @PathVariable Long educationId,
            @RequestBody InstructorEducation update) {
        return ResponseEntity.ok(
                instructorProfileService.updateEducation(
                        profileId, educationId, update));
    }

    // Delete an education entry
    @DeleteMapping("/{profileId}/educations/{educationId}")
    public ResponseEntity<Void> deleteEducation(
            @PathVariable Long profileId,
            @PathVariable Long educationId) {
        instructorProfileService.deleteEducation(profileId, educationId);

        return ResponseEntity.noContent().build();
    }

    // Get the certifications of an instructor
    @GetMapping("/{profileId}/certifications")
    public ResponseEntity<List<InstructorCertification>> getCertifications(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getCertifications(profileId));
    }

    // Add a certification entry
    @PostMapping("/{profileId}/certifications")
    public ResponseEntity<InstructorCertification> addCertification(
            @PathVariable Long profileId,
            @RequestBody InstructorCertification certification) {
        InstructorCertification createdCertification =
                instructorProfileService.addCertification(
                        profileId, certification);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCertification);
    }

    // Update a certification entry
    @PutMapping("/{profileId}/certifications/{certificationId}")
    public ResponseEntity<InstructorCertification> updateCertification(
            @PathVariable Long profileId,
            @PathVariable Long certificationId,
            @RequestBody InstructorCertification update) {
        return ResponseEntity.ok(
                instructorProfileService.updateCertification(
                        profileId, certificationId, update));
    }

    // Delete a certification entry
    @DeleteMapping("/{profileId}/certifications/{certificationId}")
    public ResponseEntity<Void> deleteCertification(
            @PathVariable Long profileId,
            @PathVariable Long certificationId) {
        instructorProfileService.deleteCertification(
                profileId, certificationId);

        return ResponseEntity.noContent().build();
    }

    // Get the weekly availability of an instructor
    @GetMapping("/{profileId}/availabilities")
    public ResponseEntity<List<InstructorAvailability>> getAvailabilities(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getAvailabilities(profileId));
    }

    // Add an availability slot
    @PostMapping("/{profileId}/availabilities")
    public ResponseEntity<InstructorAvailability> addAvailability(
            @PathVariable Long profileId,
            @RequestBody InstructorAvailability availability) {
        InstructorAvailability createdAvailability =
                instructorProfileService.addAvailability(
                        profileId, availability);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdAvailability);
    }

    // Update an availability slot
    @PutMapping("/{profileId}/availabilities/{availabilityId}")
    public ResponseEntity<InstructorAvailability> updateAvailability(
            @PathVariable Long profileId,
            @PathVariable Long availabilityId,
            @RequestBody InstructorAvailability update) {
        return ResponseEntity.ok(
                instructorProfileService.updateAvailability(
                        profileId, availabilityId, update));
    }

    // Delete an availability slot
    @DeleteMapping("/{profileId}/availabilities/{availabilityId}")
    public ResponseEntity<Void> deleteAvailability(
            @PathVariable Long profileId,
            @PathVariable Long availabilityId) {
        instructorProfileService.deleteAvailability(
                profileId, availabilityId);

        return ResponseEntity.noContent().build();
    }

    // Get the social links of an instructor
    @GetMapping("/{profileId}/social-links")
    public ResponseEntity<List<InstructorSocialLink>> getSocialLinks(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getSocialLinks(profileId));
    }

    // Add a social link
    @PostMapping("/{profileId}/social-links")
    public ResponseEntity<InstructorSocialLink> addSocialLink(
            @PathVariable Long profileId,
            @RequestBody InstructorSocialLink socialLink) {
        InstructorSocialLink createdSocialLink =
                instructorProfileService.addSocialLink(
                        profileId, socialLink);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdSocialLink);
    }

    // Update a social link
    @PutMapping("/{profileId}/social-links/{socialLinkId}")
    public ResponseEntity<InstructorSocialLink> updateSocialLink(
            @PathVariable Long profileId,
            @PathVariable Long socialLinkId,
            @RequestBody InstructorSocialLink update) {
        return ResponseEntity.ok(
                instructorProfileService.updateSocialLink(
                        profileId, socialLinkId, update));
    }

    // Delete a social link
    @DeleteMapping("/{profileId}/social-links/{socialLinkId}")
    public ResponseEntity<Void> deleteSocialLink(
            @PathVariable Long profileId,
            @PathVariable Long socialLinkId) {
        instructorProfileService.deleteSocialLink(
                profileId, socialLinkId);

        return ResponseEntity.noContent().build();
    }

    // Upload a profile picture, the returned path is applied through a change
    // request because the attribute is sensitive
    @PostMapping("/{profileId}/picture")
    public ResponseEntity<String> uploadProfilePicture(
            @PathVariable Long profileId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(instructorProfileService.uploadProfilePicture(
                        profileId, file));
    }

    // Upload a qualification document, applied through a change request too
    @PostMapping("/{profileId}/qualification-document")
    public ResponseEntity<String> uploadQualificationDocument(
            @PathVariable Long profileId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(instructorProfileService.uploadQualificationDocument(
                        profileId, file));
    }

    // Request a change to the sensitive attributes of a profile
    @PostMapping("/{profileId}/change-requests")
    public ResponseEntity<InstructorProfileChangeRequest> requestProfileChange(
            @PathVariable Long profileId,
            @RequestBody InstructorProfileChangeRequest request) {
        InstructorProfileChangeRequest createdRequest =
                instructorProfileService.requestProfileChange(
                        profileId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdRequest);
    }

    // Get the change requests of an instructor profile
    @GetMapping("/{profileId}/change-requests")
    public ResponseEntity<List<InstructorProfileChangeRequest>>
            getProfileChanges(@PathVariable Long profileId) {
        return ResponseEntity.ok(
                instructorProfileService.getProfileChanges(profileId));
    }

    // Get the profile change requests waiting for a review
    @GetMapping("/change-requests")
    public ResponseEntity<List<InstructorProfileChangeRequest>>
            getPendingProfileChanges() {
        return ResponseEntity.ok(
                instructorProfileService.getPendingProfileChanges());
    }

    // Approve a profile change request and apply the pending attributes
    @PutMapping("/change-requests/{requestId}/approve")
    public ResponseEntity<InstructorProfileChangeRequest> approveProfileChange(
            @PathVariable Long requestId) {
        return ResponseEntity.ok(
                instructorProfileService.approveProfileChange(requestId));
    }

    // Reject a profile change request, the reason is kept with the decision
    @PutMapping("/change-requests/{requestId}/reject")
    public ResponseEntity<InstructorProfileChangeRequest> rejectProfileChange(
            @PathVariable Long requestId,
            @RequestBody(required = false) InstructorProfileChangeRequest
                    decision) {
        return ResponseEntity.ok(
                instructorProfileService.rejectProfileChange(
                        requestId,
                        decision == null
                                ? null
                                : decision.getRejectionReason()));
    }
}
