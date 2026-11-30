package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.QuestionBank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing QuestionBank records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuestionBankRepository
        extends JpaRepository<QuestionBank, Long> {

    List<QuestionBank> findByCourseIdOrderByTitleAsc(Long courseId);
}
