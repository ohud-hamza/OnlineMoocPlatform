package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing QuizAnswer records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    List<QuizAnswer> findByAttemptId(Long attemptId);

    List<QuizAnswer> findByQuestionId(Long questionId);

    void deleteByAttemptId(Long attemptId);
}
