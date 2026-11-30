package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CourseWishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing CourseWishlist records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CourseWishlistRepository extends JpaRepository<CourseWishlist, Long> {

    List<CourseWishlist> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<CourseWishlist> findByUserIdAndCourseId(Long userId, Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    long countByCourseId(Long courseId);
}
