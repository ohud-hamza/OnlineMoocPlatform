package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Question records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizIdOrderBySortOrderAsc(Long quizId);

    List<Question> findByQuestionBankIdOrderBySortOrderAsc(
            Long questionBankId);

    long countByQuestionBankId(Long questionBankId);
}
