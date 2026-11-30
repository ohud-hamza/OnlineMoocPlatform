package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Lesson records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findBySectionIdOrderBySortOrderAsc(Long sectionId);

    List<Lesson> findBySectionCourseId(Long courseId);
}
