package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.LessonProgress;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.LessonProgressRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.LessonProgressService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LessonProgressServiceImpl
        implements LessonProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final AuditLogService auditLogService;

    public LessonProgressServiceImpl(
            LessonProgressRepository lessonProgressRepository,
            AuditLogService auditLogService) {
        this.lessonProgressRepository = lessonProgressRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public LessonProgress getProgressById(Long id) {
        return lessonProgressRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Lesson progress not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonProgress> getAllProgress() {
        return lessonProgressRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonProgress> getProgressByEnrollment(
            Long enrollmentId) {
        return lessonProgressRepository
                .findByEnrollmentId(enrollmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonProgress> getProgressByLesson(Long lessonId) {
        return lessonProgressRepository.findByLessonId(lessonId);
    }

    @Override
    public LessonProgress createProgress(LessonProgress progress) {
        if (progress.isCompleted()
                && progress.getCompletedAt() == null) {
            progress.setCompletedAt(LocalDateTime.now());
        }

        LessonProgress savedProgress =
                lessonProgressRepository.save(progress);

        auditLogService.record(
                savedProgress.isCompleted()
                        ? "LESSON_COMPLETED"
                        : "LESSON_PROGRESS_CREATED",
                "LessonProgress",
                savedProgress.getId(),
                completionDetails(savedProgress));

        return savedProgress;
    }

    @Override
    public LessonProgress updateProgress(
            Long id,
            LessonProgress updatedProgress) {
        LessonProgress existingProgress = getProgressById(id);

        boolean wasCompleted = existingProgress.isCompleted();

        existingProgress.setLastPositionSeconds(
                updatedProgress.getLastPositionSeconds());
        existingProgress.setCompleted(
                updatedProgress.isCompleted());

        if (existingProgress.isCompleted()
                && existingProgress.getCompletedAt() == null) {
            existingProgress.setCompletedAt(LocalDateTime.now());
        }

        LessonProgress savedProgress =
                lessonProgressRepository.save(existingProgress);

        if (!wasCompleted && savedProgress.isCompleted()) {
            auditLogService.record(
                    "LESSON_COMPLETED",
                    "LessonProgress",
                    savedProgress.getId(),
                    completionDetails(savedProgress));
        }

        return savedProgress;
    }

    @Override
    public LessonProgress completeLesson(Long id) {
        LessonProgress existingProgress = getProgressById(id);

        boolean wasCompleted = existingProgress.isCompleted();

        existingProgress.setCompleted(true);

        if (existingProgress.getCompletedAt() == null) {
            existingProgress.setCompletedAt(LocalDateTime.now());
        }

        LessonProgress savedProgress =
                lessonProgressRepository.save(existingProgress);

        if (!wasCompleted) {
            auditLogService.record(
                    "LESSON_COMPLETED",
                    "LessonProgress",
                    savedProgress.getId(),
                    completionDetails(savedProgress));
        }

        return savedProgress;
    }

    @Override
    public void deleteProgress(Long id) {
        LessonProgress progress = getProgressById(id);

        String details = "enrollment="
                + progress.getEnrollment().getId()
                + ", lesson=" + progress.getLesson().getId()
                + ", completed=" + progress.isCompleted();

        lessonProgressRepository.delete(progress);

        auditLogService.record(
                "LESSON_PROGRESS_DELETED",
                "LessonProgress",
                id,
                details);
    }

    private String completionDetails(
            LessonProgress progress) {
        return "enrollment=" + progress.getEnrollment().getId()
                + ", lesson=" + progress.getLesson().getId()
                + ", positionSeconds="
                + progress.getLastPositionSeconds()
                + ", completedAt=" + progress.getCompletedAt();
    }
}
