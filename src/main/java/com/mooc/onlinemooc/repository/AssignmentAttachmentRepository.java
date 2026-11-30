package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.AssignmentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing AssignmentAttachment records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface AssignmentAttachmentRepository
        extends JpaRepository<AssignmentAttachment, Long> {

    List<AssignmentAttachment> findByAssignmentIdOrderByUploadedAtAsc(
            Long assignmentId);

    long countByAssignmentId(Long assignmentId);

    void deleteByAssignmentId(Long assignmentId);
}
