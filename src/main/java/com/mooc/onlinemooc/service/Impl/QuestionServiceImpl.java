package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Question;
import com.mooc.onlinemooc.entity.QuestionBank;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.QuestionBankRepository;
import com.mooc.onlinemooc.repository.QuestionRepository;
import com.mooc.onlinemooc.service.QuestionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionBankRepository questionBankRepository;

    public QuestionServiceImpl(
            QuestionRepository questionRepository,
            QuestionBankRepository questionBankRepository) {
        this.questionRepository = questionRepository;
        this.questionBankRepository = questionBankRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Question not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Question> getQuestionsByQuiz(Long quizId) {
        return questionRepository
                .findByQuizIdOrderBySortOrderAsc(quizId);
    }

    @Override
    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    @Override
    public Question updateQuestion(
            Long id,
            Question updatedQuestion) {
        Question existingQuestion = getQuestionById(id);

        existingQuestion.setQuestionText(
                updatedQuestion.getQuestionText());

        if (updatedQuestion.getQuestionType() != null) {
            existingQuestion.setQuestionType(
                    updatedQuestion.getQuestionType());
        }

        if (updatedQuestion.getMarks() != null) {
            existingQuestion.setMarks(updatedQuestion.getMarks());
        }

        if (updatedQuestion.getSortOrder() != null) {
            existingQuestion.setSortOrder(
                    updatedQuestion.getSortOrder());
        }

        // The reference answer is what lets the grading service score a
        // short answer without a human reading it
        if (updatedQuestion.getExpectedAnswer() != null) {
            existingQuestion.setExpectedAnswer(
                    updatedQuestion.getExpectedAnswer());
        }

        return questionRepository.save(existingQuestion);
    }

    @Override
    public void deleteQuestion(Long id) {
        Question question = getQuestionById(id);

        // A pooled question takes its row out of the bank, so the cached
        // size of that bank follows the deletion
        QuestionBank bank = question.getQuestionBank();

        questionRepository.delete(question);

        if (bank != null) {
            bank.setQuestionCount((int) questionRepository
                    .countByQuestionBankId(bank.getId()));

            questionBankRepository.save(bank);
        }
    }
}
