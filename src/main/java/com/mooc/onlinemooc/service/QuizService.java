package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Quiz;

import java.util.List;

public interface QuizService {

    Quiz getQuizById(Long id);

    List<Quiz> getAllQuizzes();

    List<Quiz> getQuizzesByCourse(Long courseId);

    Quiz createQuiz(Quiz quiz);

    Quiz updateQuiz(
            Long id,
            Quiz updatedQuiz);

    void deleteQuiz(Long id);
}
