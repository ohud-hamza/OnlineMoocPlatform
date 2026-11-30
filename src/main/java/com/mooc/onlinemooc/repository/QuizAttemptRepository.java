package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing QuizAttempt records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByQuizId(Long quizId);

    List<QuizAttempt> findByStudentId(Long studentId);

    List<QuizAttempt> findByQuizIdAndStudentId(
            Long quizId,
            Long studentId);

    // An attempt still running for the pair, at most one by construction
    Optional<QuizAttempt> findFirstByQuizIdAndStudentIdAndSubmittedAtIsNull(
            Long quizId,
            Long studentId);

    List<QuizAttempt> findByQuizIdAndStudentIdAndSubmittedAtIsNull(
            Long quizId,
            Long studentId);

    // Only a submitted attempt used up one of the allowed attempts
    long countByQuizIdAndStudentIdAndSubmittedAtIsNotNull(
            Long quizId,
            Long studentId);

    long countByQuizIdAndStudentId(
            Long quizId,
            Long studentId);
}
