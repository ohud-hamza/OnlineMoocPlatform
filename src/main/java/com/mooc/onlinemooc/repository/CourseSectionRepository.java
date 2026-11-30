package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CourseSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing CourseSection records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CourseSectionRepository extends JpaRepository<CourseSection, Long> {

    List<CourseSection> findByCourseIdOrderBySortOrderAsc(Long courseId);
}
