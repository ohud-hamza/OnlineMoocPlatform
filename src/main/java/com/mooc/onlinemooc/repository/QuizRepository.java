package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Quiz records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourseId(Long courseId);
}
