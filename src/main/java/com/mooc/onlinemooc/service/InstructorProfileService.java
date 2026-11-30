package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.InstructorAvailability;
import com.mooc.onlinemooc.entity.InstructorCertification;
import com.mooc.onlinemooc.entity.InstructorEducation;
import com.mooc.onlinemooc.entity.InstructorExperience;
import com.mooc.onlinemooc.entity.InstructorProfile;
import com.mooc.onlinemooc.entity.InstructorProfileChangeRequest;
import com.mooc.onlinemooc.entity.InstructorSocialLink;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface InstructorProfileService {

    InstructorProfile getProfile(Long profileId);

    // Only the non-sensitive attributes are editable in place
    InstructorProfile updateProfile(
            Long profileId,
            InstructorProfile update);

    List<InstructorExperience> getExperiences(Long profileId);

    InstructorExperience addExperience(
            Long profileId,
            InstructorExperience experience);

    InstructorExperience updateExperience(
            Long profileId,
            Long experienceId,
            InstructorExperience update);

    void deleteExperience(Long profileId, Long experienceId);

    List<InstructorEducation> getEducations(Long profileId);

    InstructorEducation addEducation(
            Long profileId,
            InstructorEducation education);

    InstructorEducation updateEducation(
            Long profileId,
            Long educationId,
            InstructorEducation update);

    void deleteEducation(Long profileId, Long educationId);

    List<InstructorCertification> getCertifications(Long profileId);

    InstructorCertification addCertification(
            Long profileId,
            InstructorCertification certification);

    InstructorCertification updateCertification(
            Long profileId,
            Long certificationId,
            InstructorCertification update);

    void deleteCertification(Long profileId, Long certificationId);

    List<InstructorAvailability> getAvailabilities(Long profileId);

    InstructorAvailability addAvailability(
            Long profileId,
            InstructorAvailability availability);

    InstructorAvailability updateAvailability(
            Long profileId,
            Long availabilityId,
            InstructorAvailability update);

    void deleteAvailability(Long profileId, Long availabilityId);

    List<InstructorSocialLink> getSocialLinks(Long profileId);

    InstructorSocialLink addSocialLink(
            Long profileId,
            InstructorSocialLink socialLink);

    InstructorSocialLink updateSocialLink(
            Long profileId,
            Long socialLinkId,
            InstructorSocialLink update);

    void deleteSocialLink(Long profileId, Long socialLinkId);

    // An upload only stores the file and returns its path, the attribute is
    // changed through a change request because it is sensitive
    String uploadProfilePicture(Long profileId, MultipartFile file);

    String uploadQualificationDocument(
            Long profileId,
            MultipartFile file);

    InstructorProfileChangeRequest requestProfileChange(
            Long profileId,
            InstructorProfileChangeRequest request);

    List<InstructorProfileChangeRequest> getProfileChanges(
            Long profileId);

    List<InstructorProfileChangeRequest> getPendingProfileChanges();

    InstructorProfileChangeRequest approveProfileChange(Long requestId);

    InstructorProfileChangeRequest rejectProfileChange(
            Long requestId,
            String reason);
}
