package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.LessonProgress;

import java.util.List;

public interface LessonProgressService {

    LessonProgress getProgressById(Long id);

    List<LessonProgress> getAllProgress();

    List<LessonProgress> getProgressByEnrollment(Long enrollmentId);

    List<LessonProgress> getProgressByLesson(Long lessonId);

    LessonProgress createProgress(LessonProgress progress);

    LessonProgress updateProgress(
            Long id,
            LessonProgress updatedProgress);

    LessonProgress completeLesson(Long id);

    void deleteProgress(Long id);
}
