package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.QuizAttemptResponse;
import com.mooc.onlinemooc.entity.QuizAnswer;
import com.mooc.onlinemooc.entity.QuizAttempt;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.PeerReviewRepository;
import com.mooc.onlinemooc.repository.QuizAnswerRepository;
import com.mooc.onlinemooc.repository.QuizAttemptRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.QuizAttemptService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuizAttemptServiceImpl
        implements QuizAttemptService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final PeerReviewRepository peerReviewRepository;
    private final AuditLogService auditLogService;

    public QuizAttemptServiceImpl(
            QuizAttemptRepository quizAttemptRepository,
            QuizAnswerRepository quizAnswerRepository,
            PeerReviewRepository peerReviewRepository,
            AuditLogService auditLogService) {
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.peerReviewRepository = peerReviewRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public QuizAttemptResponse getAttemptById(Long id) {
        return toResponse(getAttempt(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getAllAttempts() {
        return quizAttemptRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getAttemptsByQuiz(Long quizId) {
        return quizAttemptRepository.findByQuizId(quizId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getAttemptsByStudent(Long studentId) {
        return quizAttemptRepository.findByStudentId(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // The answers and their peer reviews belong to the attempt and go first,
    // otherwise the foreign keys refuse the removal
    @Override
    public void deleteAttempt(Long id) {
        QuizAttempt attempt = getAttempt(id);

        String details = "quiz=" + attempt.getQuiz().getId()
                + ", student=" + attempt.getStudent().getId()
                + ", score=" + attempt.getScore();

        List<Long> answerIds = quizAnswerRepository
                .findByAttemptId(id)
                .stream()
                .map(QuizAnswer::getId)
                .toList();

        if (!answerIds.isEmpty()) {
            peerReviewRepository.deleteByAnswerIdIn(answerIds);
            quizAnswerRepository.deleteByAttemptId(id);
        }

        quizAttemptRepository.delete(attempt);

        auditLogService.record(
                "QUIZ_ATTEMPT_DELETED",
                "QuizAttempt",
                id,
                details);
    }

    private QuizAttempt getAttempt(Long id) {
        return quizAttemptRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Quiz attempt not found: " + id));
    }

    private QuizAttemptResponse toResponse(QuizAttempt attempt) {
        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getFullName(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                attempt.getScore(),
                attempt.getPassed(),
                attempt.getSubmittedAt() != null
                        && attempt.getScore() == null);
    }
}
