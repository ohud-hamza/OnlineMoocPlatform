package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Lesson;
import com.mooc.onlinemooc.service.LessonService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    // Get all lessons
    @GetMapping
    public ResponseEntity<List<Lesson>> getAllLessons() {
        return ResponseEntity.ok(
                lessonService.getAllLessons());
    }

    // Get lesson by ID
    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getLessonById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                lessonService.getLessonById(id));
    }

    // Get all lessons of a section
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<Lesson>> getLessonsBySection(
            @PathVariable Long sectionId) {
        return ResponseEntity.ok(
                lessonService.getLessonsBySection(sectionId));
    }

    // Create a lesson
    @PostMapping
    public ResponseEntity<Lesson> createLesson(
            @RequestBody Lesson lesson) {
        Lesson createdLesson =
                lessonService.createLesson(lesson);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdLesson);
    }

    // Update a lesson
    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable Long id,
            @RequestBody Lesson lesson) {
        return ResponseEntity.ok(
                lessonService.updateLesson(id, lesson));
    }

    // Delete a lesson
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(
            @PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
