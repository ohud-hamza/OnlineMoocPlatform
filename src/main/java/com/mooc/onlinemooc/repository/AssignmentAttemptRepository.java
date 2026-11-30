package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.AssignmentAttempt;
import com.mooc.onlinemooc.entity.AssignmentAttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing AssignmentAttempt records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface AssignmentAttemptRepository
        extends JpaRepository<AssignmentAttempt, Long> {

    List<AssignmentAttempt> findByAssignmentIdOrderBySubmittedAtDesc(
            Long assignmentId);

    List<AssignmentAttempt> findByStudentIdOrderBySubmittedAtDesc(
            Long studentId);

    List<AssignmentAttempt> findByAssignmentIdAndStudentIdOrderByAttemptNumberAsc(
            Long assignmentId,
            Long studentId);

    boolean existsByAssignmentIdAndStudentId(
            Long assignmentId,
            Long studentId);

    long countByAssignmentId(Long assignmentId);

    long countByAssignmentIdAndStudentId(
            Long assignmentId,
            Long studentId);

    long countByAssignmentIdAndLateTrue(Long assignmentId);

    long countByAssignmentIdAndStatus(
            Long assignmentId,
            AssignmentAttemptStatus status);

    // Used when a submission is graded, so the attempt it carries follows
    Optional<AssignmentAttempt> findFirstBySubmissionId(Long submissionId);

    // Used before a submission is removed: the attempt records the hand-in
    // and outlives the work, so its reference is cleared instead
    List<AssignmentAttempt> findBySubmissionId(Long submissionId);
}
