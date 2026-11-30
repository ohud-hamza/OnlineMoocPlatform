package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.QuizScheduleRequest;
import com.mooc.onlinemooc.dto.QuizScheduleResponse;
import com.mooc.onlinemooc.dto.QuizScheduleUpdateRequest;
import com.mooc.onlinemooc.entity.Quiz;
import com.mooc.onlinemooc.entity.QuizSchedule;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.QuizRepository;
import com.mooc.onlinemooc.repository.QuizScheduleRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.QuizScheduleService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class QuizScheduleServiceImpl
        implements QuizScheduleService {

    private final QuizScheduleRepository quizScheduleRepository;
    private final QuizRepository quizRepository;
    private final AuditLogService auditLogService;

    public QuizScheduleServiceImpl(
            QuizScheduleRepository quizScheduleRepository,
            QuizRepository quizRepository,
            AuditLogService auditLogService) {
        this.quizScheduleRepository = quizScheduleRepository;
        this.quizRepository = quizRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public QuizScheduleResponse getScheduleById(Long id) {
        return toResponse(getSchedule(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizScheduleResponse> getSchedulesByQuiz(Long quizId) {
        return quizScheduleRepository
                .findByQuizIdOrderByOpenAtAsc(quizId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public QuizScheduleResponse createSchedule(
            QuizScheduleRequest request) {
        if (request == null || request.quizId() == null) {
            throw new IllegalArgumentException(
                    "A quiz id is required");
        }

        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new NotFoundException(
                        "Quiz not found: " + request.quizId()));

        if (request.openAt() == null || request.closeAt() == null) {
            throw new IllegalArgumentException(
                    "An opening and a closing time are required");
        }

        requireCloseAfterOpen(request.openAt(), request.closeAt());

        QuizSchedule schedule = new QuizSchedule();
        schedule.setQuiz(quiz);
        schedule.setOpenAt(request.openAt());
        schedule.setCloseAt(request.closeAt());

        QuizSchedule savedSchedule =
                quizScheduleRepository.save(schedule);

        auditLogService.record(
                "QUIZ_SCHEDULE_CREATED",
                "QuizSchedule",
                savedSchedule.getId(),
                "quiz=" + quiz.getId()
                        + ", openAt=" + savedSchedule.getOpenAt()
                        + ", closeAt=" + savedSchedule.getCloseAt());

        return toResponse(savedSchedule);
    }

    @Override
    public QuizScheduleResponse updateSchedule(
            Long id,
            QuizScheduleUpdateRequest request) {
        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException(
                    "No schedule field to update");
        }

        QuizSchedule schedule = getSchedule(id);

        if (request.openAt() != null) {
            schedule.setOpenAt(request.openAt());
        }

        if (request.closeAt() != null) {
            schedule.setCloseAt(request.closeAt());
        }

        requireCloseAfterOpen(
                schedule.getOpenAt(), schedule.getCloseAt());

        QuizSchedule savedSchedule =
                quizScheduleRepository.save(schedule);

        auditLogService.record(
                "QUIZ_SCHEDULE_UPDATED",
                "QuizSchedule",
                savedSchedule.getId(),
                "quiz=" + savedSchedule.getQuiz().getId()
                        + ", openAt=" + savedSchedule.getOpenAt()
                        + ", closeAt=" + savedSchedule.getCloseAt());

        return toResponse(savedSchedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        QuizSchedule schedule = getSchedule(id);

        String details = "quiz=" + schedule.getQuiz().getId()
                + ", openAt=" + schedule.getOpenAt()
                + ", closeAt=" + schedule.getCloseAt();

        quizScheduleRepository.delete(schedule);

        auditLogService.record(
                "QUIZ_SCHEDULE_DELETED",
                "QuizSchedule",
                id,
                details);
    }

    private QuizSchedule getSchedule(Long id) {
        return quizScheduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Quiz schedule not found: " + id));
    }

    private void requireCloseAfterOpen(
            LocalDateTime openAt,
            LocalDateTime closeAt) {
        if (!closeAt.isAfter(openAt)) {
            throw new IllegalArgumentException(
                    "The closing time must be after the opening time");
        }
    }

    private QuizScheduleResponse toResponse(QuizSchedule schedule) {
        return new QuizScheduleResponse(
                schedule.getId(),
                schedule.getQuiz().getId(),
                schedule.getQuiz().getTitle(),
                schedule.getOpenAt(),
                schedule.getCloseAt(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt());
    }
}
