package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Quiz;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.QuizRepository;
import com.mooc.onlinemooc.service.QuizService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;

    public QuizServiceImpl(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Quiz not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Quiz> getQuizzesByCourse(Long courseId) {
        return quizRepository.findByCourseId(courseId);
    }

    @Override
    public Quiz createQuiz(Quiz quiz) {
        return quizRepository.save(quiz);
    }

    @Override
    public Quiz updateQuiz(
            Long id,
            Quiz updatedQuiz) {
        Quiz existingQuiz = getQuizById(id);

        existingQuiz.setTitle(updatedQuiz.getTitle());
        existingQuiz.setDescription(updatedQuiz.getDescription());

        if (updatedQuiz.getPassingScore() != null) {
            existingQuiz.setPassingScore(
                    updatedQuiz.getPassingScore());
        }

        existingQuiz.setTimeLimitMinutes(
                updatedQuiz.getTimeLimitMinutes());
        existingQuiz.setMaxAttempts(updatedQuiz.getMaxAttempts());

        if (updatedQuiz.getQuestionCount() != null
                && updatedQuiz.getQuestionCount() < 1) {
            throw new IllegalArgumentException(
                    "The question count must be positive");
        }

        existingQuiz.setQuestionCount(
                updatedQuiz.getQuestionCount());

        return quizRepository.save(existingQuiz);
    }

    @Override
    public void deleteQuiz(Long id) {
        Quiz quiz = getQuizById(id);
        quizRepository.delete(quiz);
    }
}
