package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.LessonResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing LessonResource records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface LessonResourceRepository extends JpaRepository<LessonResource, Long> {

    List<LessonResource> findByLessonId(Long lessonId);
}
