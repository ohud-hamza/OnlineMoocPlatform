package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.QuizAnswer;
import com.mooc.onlinemooc.service.QuizAnswerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Read only view of the stored answers. Answers are written by the grading
 * service when the student submits, which is what keeps the awarded marks out
 * of reach of the caller.
 */
@RestController
@RequestMapping("/quiz-answers")
public class QuizAnswerController {

    private final QuizAnswerService quizAnswerService;

    public QuizAnswerController(
            QuizAnswerService quizAnswerService) {
        this.quizAnswerService = quizAnswerService;
    }

    // Get all quiz answers
    @GetMapping
    public ResponseEntity<List<QuizAnswer>> getAllAnswers() {
        return ResponseEntity.ok(
                quizAnswerService.getAllAnswers());
    }

    // Get quiz answer by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuizAnswer> getAnswerById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                quizAnswerService.getAnswerById(id));
    }

    // Get all answers of an attempt
    @GetMapping("/attempt/{attemptId}")
    public ResponseEntity<List<QuizAnswer>> getAnswersByAttempt(
            @PathVariable Long attemptId) {
        return ResponseEntity.ok(
                quizAnswerService.getAnswersByAttempt(attemptId));
    }

    // Get all answers given to a question
    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<QuizAnswer>> getAnswersByQuestion(
            @PathVariable Long questionId) {
        return ResponseEntity.ok(
                quizAnswerService.getAnswersByQuestion(questionId));
    }
}
