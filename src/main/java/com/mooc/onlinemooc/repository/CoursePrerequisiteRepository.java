package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CoursePrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing CoursePrerequisite records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CoursePrerequisiteRepository extends JpaRepository<CoursePrerequisite, Long> {

    List<CoursePrerequisite> findByCourseIdOrderByRequiredDesc(Long courseId);

    // Only a required prerequisite gates a new enrollment, a recommended one
    // is advisory
    List<CoursePrerequisite> findByCourseIdAndRequiredTrue(Long courseId);

    boolean existsByCourseIdAndPrerequisiteCourseId(
            Long courseId,
            Long prerequisiteCourseId);

    long countByCourseId(Long courseId);
}
