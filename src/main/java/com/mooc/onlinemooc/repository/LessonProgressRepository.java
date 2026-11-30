package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing LessonProgress records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    List<LessonProgress> findByEnrollmentId(Long enrollmentId);

    List<LessonProgress> findByLessonId(Long lessonId);
}
