package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.QuizAnswer;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.QuizAnswerRepository;
import com.mooc.onlinemooc.service.QuizAnswerService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuizAnswerServiceImpl implements QuizAnswerService {

    private final QuizAnswerRepository quizAnswerRepository;

    public QuizAnswerServiceImpl(
            QuizAnswerRepository quizAnswerRepository) {
        this.quizAnswerRepository = quizAnswerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public QuizAnswer getAnswerById(Long id) {
        return quizAnswerRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Quiz answer not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAnswer> getAllAnswers() {
        return quizAnswerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAnswer> getAnswersByAttempt(Long attemptId) {
        return quizAnswerRepository.findByAttemptId(attemptId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAnswer> getAnswersByQuestion(Long questionId) {
        return quizAnswerRepository.findByQuestionId(questionId);
    }
}
