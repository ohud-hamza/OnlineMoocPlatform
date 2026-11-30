package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing InstructorProfile records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface InstructorProfileRepository extends JpaRepository<InstructorProfile, Long> {

    Optional<InstructorProfile> findByUserId(Long userId);

    Page<InstructorProfile> findByApprovalStatus(
            InstructorApprovalStatus approvalStatus,
            Pageable pageable);

    List<InstructorProfile> findByApprovalStatusOrderByReviewedAtDesc(
            InstructorApprovalStatus approvalStatus);

    List<InstructorProfile> findByApprovalStatusOrderBySubmittedAtAsc(
            InstructorApprovalStatus approvalStatus);
}
