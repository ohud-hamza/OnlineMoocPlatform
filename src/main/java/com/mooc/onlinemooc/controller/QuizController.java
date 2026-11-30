package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Quiz;
import com.mooc.onlinemooc.service.QuizService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    // Get all quizzes
    @GetMapping
    public ResponseEntity<List<Quiz>> getAllQuizzes() {
        return ResponseEntity.ok(
                quizService.getAllQuizzes());
    }

    // Get quiz by ID
    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                quizService.getQuizById(id));
    }

    // Get all quizzes of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Quiz>> getQuizzesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                quizService.getQuizzesByCourse(courseId));
    }

    // Create a quiz
    @PostMapping
    public ResponseEntity<Quiz> createQuiz(
            @RequestBody Quiz quiz) {
        Quiz createdQuiz =
                quizService.createQuiz(quiz);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdQuiz);
    }

    // Update a quiz
    @PutMapping("/{id}")
    public ResponseEntity<Quiz> updateQuiz(
            @PathVariable Long id,
            @RequestBody Quiz quiz) {
        return ResponseEntity.ok(
                quizService.updateQuiz(id, quiz));
    }

    // Delete a quiz
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(
            @PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }
}
