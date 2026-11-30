package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Question;

import java.util.List;

public interface QuestionService {

    Question getQuestionById(Long id);

    List<Question> getAllQuestions();

    List<Question> getQuestionsByQuiz(Long quizId);

    Question createQuestion(Question question);

    Question updateQuestion(
            Long id,
            Question updatedQuestion);

    void deleteQuestion(Long id);
}
