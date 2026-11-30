package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorPayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing InstructorPayout records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface InstructorPayoutRepository extends JpaRepository<InstructorPayout, Long> {

    List<InstructorPayout> findByInstructorIdOrderByCreatedAtDesc(
            Long instructorId);

    List<InstructorPayout> findByStatusOrderByCreatedAtDesc(String status);
}
