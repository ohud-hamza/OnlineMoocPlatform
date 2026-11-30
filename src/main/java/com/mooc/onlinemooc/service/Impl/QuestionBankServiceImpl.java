package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.QuestionBankRequest;
import com.mooc.onlinemooc.dto.QuestionBankResponse;
import com.mooc.onlinemooc.dto.QuestionBankUpdateRequest;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.Question;
import com.mooc.onlinemooc.entity.QuestionBank;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.QuestionBankRepository;
import com.mooc.onlinemooc.repository.QuestionRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.QuestionBankService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuestionBankServiceImpl
        implements QuestionBankService {

    private final QuestionBankRepository questionBankRepository;
    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final AuditLogService auditLogService;

    public QuestionBankServiceImpl(
            QuestionBankRepository questionBankRepository,
            QuestionRepository questionRepository,
            CourseRepository courseRepository,
            AuditLogService auditLogService) {
        this.questionBankRepository = questionBankRepository;
        this.questionRepository = questionRepository;
        this.courseRepository = courseRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionBankResponse getBankById(Long id) {
        return toResponse(getBank(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionBankResponse> getBanksByCourse(Long courseId) {
        return questionBankRepository
                .findByCourseIdOrderByTitleAsc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public QuestionBankResponse createBank(
            QuestionBankRequest request) {
        if (request == null || request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A course id is required");
        }

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + request.courseId()));

        String title = requireText(request.title(), "title");

        requireTitleAvailable(course.getId(), null, title);

        QuestionBank bank = new QuestionBank();
        bank.setCourse(course);
        bank.setTitle(title);
        bank.setDescription(request.description());

        QuestionBank savedBank = questionBankRepository.save(bank);

        auditLogService.record(
                "QUESTION_BANK_CREATED",
                "QuestionBank",
                savedBank.getId(),
                "course=" + course.getId()
                        + ", title=" + savedBank.getTitle());

        return toResponse(savedBank);
    }

    @Override
    public QuestionBankResponse updateBank(
            Long id,
            QuestionBankUpdateRequest request) {
        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException(
                    "No question bank field to update");
        }

        QuestionBank bank = getBank(id);

        if (request.title() != null) {
            String title = requireText(request.title(), "title");

            requireTitleAvailable(
                    bank.getCourse().getId(), bank.getId(), title);

            bank.setTitle(title);
        }

        if (request.description() != null) {
            bank.setDescription(request.description());
        }

        QuestionBank savedBank = questionBankRepository.save(bank);

        auditLogService.record(
                "QUESTION_BANK_UPDATED",
                "QuestionBank",
                savedBank.getId(),
                "course=" + savedBank.getCourse().getId()
                        + ", title=" + savedBank.getTitle());

        return toResponse(savedBank);
    }

    // The questions of the bank are detached first, they outlive their library
    @Override
    public void deleteBank(Long id) {
        QuestionBank bank = getBank(id);

        List<Question> questions = questionRepository
                .findByQuestionBankIdOrderBySortOrderAsc(id);

        for (Question question : questions) {
            question.setQuestionBank(null);
            questionRepository.save(question);
        }

        questionBankRepository.delete(bank);

        auditLogService.record(
                "QUESTION_BANK_DELETED",
                "QuestionBank",
                id,
                "course=" + bank.getCourse().getId()
                        + ", title=" + bank.getTitle()
                        + ", detachedQuestions=" + questions.size());
    }

    @Override
    public QuestionBankResponse attachQuestion(
            Long bankId,
            Long questionId) {
        QuestionBank bank = getBank(bankId);
        Question question = getQuestion(questionId);

        requireSameCourse(bank, question);

        question.setQuestionBank(bank);
        questionRepository.save(question);

        refreshQuestionCount(bank);

        auditLogService.record(
                "QUESTION_BANK_QUESTION_ATTACHED",
                "QuestionBank",
                bankId,
                "question=" + questionId
                        + ", quiz=" + question.getQuiz().getId());

        return toResponse(bank);
    }

    @Override
    public QuestionBankResponse detachQuestion(
            Long bankId,
            Long questionId) {
        QuestionBank bank = getBank(bankId);
        Question question = getQuestion(questionId);

        if (question.getQuestionBank() == null
                || !bank.getId().equals(
                        question.getQuestionBank().getId())) {
            throw new ConflictException(
                    "The question is not part of the bank "
                            + bankId + ": " + questionId);
        }

        question.setQuestionBank(null);
        questionRepository.save(question);

        refreshQuestionCount(bank);

        auditLogService.record(
                "QUESTION_BANK_QUESTION_DETACHED",
                "QuestionBank",
                bankId,
                "question=" + questionId
                        + ", quiz=" + question.getQuiz().getId());

        return toResponse(bank);
    }

    // A bank only ever pools the questions of its own course
    private void requireSameCourse(QuestionBank bank, Question question) {
        Long bankCourseId = bank.getCourse().getId();
        Long questionCourseId = question.getQuiz().getCourse().getId();

        if (!bankCourseId.equals(questionCourseId)) {
            throw new IllegalArgumentException(
                    "The question belongs to course "
                            + questionCourseId
                            + ", not to the course of the bank "
                            + bankCourseId);
        }
    }

    // A course keeps its bank titles distinct, ignoring case, so two banks
    // are never ambiguous in the authoring screens
    private void requireTitleAvailable(
            Long courseId,
            Long bankId,
            String title) {
        boolean taken = questionBankRepository
                .findByCourseIdOrderByTitleAsc(courseId)
                .stream()
                .anyMatch(other -> !other.getId().equals(bankId)
                        && other.getTitle().equalsIgnoreCase(title));

        if (taken) {
            throw new ConflictException(
                    "The course already has a question bank called "
                            + title);
        }
    }

    private QuestionBank getBank(Long id) {
        return questionBankRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Question bank not found: " + id));
    }

    private Question getQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Question not found: " + id));
    }

    // The pooled size is a cache of the rows, so it is recomputed after a
    // change instead of being nudged, which keeps it exact even when a
    // question leaves the bank through another path
    private void refreshQuestionCount(QuestionBank bank) {
        bank.setQuestionCount((int) questionRepository
                .countByQuestionBankId(bank.getId()));

        questionBankRepository.save(bank);
    }

    private QuestionBankResponse toResponse(QuestionBank bank) {
        return new QuestionBankResponse(
                bank.getId(),
                bank.getCourse().getId(),
                bank.getCourse().getTitle(),
                bank.getTitle(),
                bank.getDescription(),
                bank.getQuestionCount(),
                bank.getCreatedAt(),
                bank.getUpdatedAt());
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "The " + field + " is required");
        }

        return value.trim();
    }
}
