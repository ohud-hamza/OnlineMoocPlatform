package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorProfileChangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorProfileChangeRequestRepository
        extends JpaRepository<InstructorProfileChangeRequest, Long> {

    List<InstructorProfileChangeRequest>
            findByInstructorProfileIdOrderBySubmittedAtDesc(
                    Long instructorProfileId);

    List<InstructorProfileChangeRequest> findByStatusOrderBySubmittedAtAsc(
            InstructorApprovalStatus status);

    boolean existsByInstructorProfileIdAndStatus(
            Long instructorProfileId,
            InstructorApprovalStatus status);
}
