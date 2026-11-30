package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.LessonProgress;
import com.mooc.onlinemooc.service.LessonProgressService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lesson-progress")
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;

    public LessonProgressController(
            LessonProgressService lessonProgressService) {
        this.lessonProgressService = lessonProgressService;
    }

    // Get all lesson progress records
    @GetMapping
    public ResponseEntity<List<LessonProgress>> getAllProgress() {
        return ResponseEntity.ok(
                lessonProgressService.getAllProgress());
    }

    // Get lesson progress by ID
    @GetMapping("/{id}")
    public ResponseEntity<LessonProgress> getProgressById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                lessonProgressService.getProgressById(id));
    }

    // Get all progress of an enrollment
    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<List<LessonProgress>> getProgressByEnrollment(
            @PathVariable Long enrollmentId) {
        return ResponseEntity.ok(
                lessonProgressService.getProgressByEnrollment(
                        enrollmentId));
    }

    // Get all progress of a lesson
    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<LessonProgress>> getProgressByLesson(
            @PathVariable Long lessonId) {
        return ResponseEntity.ok(
                lessonProgressService.getProgressByLesson(lessonId));
    }

    // Create a lesson progress record
    @PostMapping
    public ResponseEntity<LessonProgress> createProgress(
            @RequestBody LessonProgress progress) {
        LessonProgress createdProgress =
                lessonProgressService.createProgress(progress);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdProgress);
    }

    // Update a lesson progress record
    @PutMapping("/{id}")
    public ResponseEntity<LessonProgress> updateProgress(
            @PathVariable Long id,
            @RequestBody LessonProgress progress) {
        return ResponseEntity.ok(
                lessonProgressService.updateProgress(id, progress));
    }

    // Mark a lesson as completed
    @PutMapping("/{id}/complete")
    public ResponseEntity<LessonProgress> completeLesson(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                lessonProgressService.completeLesson(id));
    }

    // Delete a lesson progress record
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgress(
            @PathVariable Long id) {
        lessonProgressService.deleteProgress(id);
        return ResponseEntity.noContent().build();
    }
}
