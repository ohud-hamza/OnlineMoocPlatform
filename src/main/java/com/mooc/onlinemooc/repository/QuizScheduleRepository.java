package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.QuizSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing QuizSchedule records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuizScheduleRepository
        extends JpaRepository<QuizSchedule, Long> {

    List<QuizSchedule> findByQuizIdOrderByOpenAtAsc(Long quizId);
}
