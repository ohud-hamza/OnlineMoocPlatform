package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing InstructorApprovalHistory records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface InstructorApprovalHistoryRepository
        extends JpaRepository<InstructorApprovalHistory, Long> {

    List<InstructorApprovalHistory> findByInstructorProfileIdOrderByCreatedAtDesc(
            Long instructorProfileId);

    List<InstructorApprovalHistory> findByReviewedByIdOrderByCreatedAtDesc(
            Long reviewedById);
}
