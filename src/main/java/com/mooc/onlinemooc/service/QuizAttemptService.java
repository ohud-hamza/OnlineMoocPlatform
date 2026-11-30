package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.QuizAttemptResponse;

import java.util.List;

/**
 * Reads and removes attempts. Opening and grading an attempt is the job of
 * {@link QuizGradingService}, which derives every mark on the server instead
 * of accepting a score from the caller.
 */
public interface QuizAttemptService {

    QuizAttemptResponse getAttemptById(Long id);

    List<QuizAttemptResponse> getAllAttempts();

    List<QuizAttemptResponse> getAttemptsByQuiz(Long quizId);

    List<QuizAttemptResponse> getAttemptsByStudent(Long studentId);

    void deleteAttempt(Long id);
}
