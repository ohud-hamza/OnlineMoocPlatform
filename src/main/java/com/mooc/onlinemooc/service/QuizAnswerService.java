package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.QuizAnswer;

import java.util.List;

public interface QuizAnswerService {

    QuizAnswer getAnswerById(Long id);

    List<QuizAnswer> getAllAnswers();

    List<QuizAnswer> getAnswersByAttempt(Long attemptId);

    List<QuizAnswer> getAnswersByQuestion(Long questionId);
}
