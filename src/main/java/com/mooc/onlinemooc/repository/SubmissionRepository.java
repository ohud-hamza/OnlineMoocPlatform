package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Submission records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentId(Long assignmentId);

    List<Submission> findByStudentId(Long studentId);

    boolean existsByAssignmentIdAndStudentId(
            Long assignmentId,
            Long studentId);

    long countByAssignmentId(Long assignmentId);
}
