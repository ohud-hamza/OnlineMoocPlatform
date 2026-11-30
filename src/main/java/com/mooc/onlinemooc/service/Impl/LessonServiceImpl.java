package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Lesson;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.LessonRepository;
import com.mooc.onlinemooc.service.LessonService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;

    public LessonServiceImpl(
            LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Lesson not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Lesson> getLessonsBySection(Long sectionId) {
        return lessonRepository
                .findBySectionIdOrderBySortOrderAsc(sectionId);
    }

    @Override
    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    @Override
    public Lesson updateLesson(
            Long id,
            Lesson updatedLesson) {
        Lesson existingLesson = getLessonById(id);

        existingLesson.setTitle(updatedLesson.getTitle());
        existingLesson.setContentType(updatedLesson.getContentType());
        existingLesson.setContentUrl(updatedLesson.getContentUrl());
        existingLesson.setTextContent(updatedLesson.getTextContent());
        existingLesson.setDurationSeconds(
                updatedLesson.getDurationSeconds());

        if (updatedLesson.getSortOrder() != null) {
            existingLesson.setSortOrder(updatedLesson.getSortOrder());
        }

        existingLesson.setPreviewAllowed(
                updatedLesson.isPreviewAllowed());

        return lessonRepository.save(existingLesson);
    }

    @Override
    public void deleteLesson(Long id) {
        Lesson lesson = getLessonById(id);
        lessonRepository.delete(lesson);
    }
}
