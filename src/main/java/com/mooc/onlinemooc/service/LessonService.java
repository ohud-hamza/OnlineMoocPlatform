package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Lesson;

import java.util.List;

public interface LessonService {

    Lesson getLessonById(Long id);

    List<Lesson> getAllLessons();

    List<Lesson> getLessonsBySection(Long sectionId);

    Lesson createLesson(Lesson lesson);

    Lesson updateLesson(
            Long id,
            Lesson updatedLesson);

    void deleteLesson(Long id);
}
