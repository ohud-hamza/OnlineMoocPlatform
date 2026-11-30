package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Review records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    List<Review> findByStudentId(Long studentId);
}
