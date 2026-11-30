package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing QuestionOption records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {

    List<QuestionOption> findByQuestionId(Long questionId);
}
