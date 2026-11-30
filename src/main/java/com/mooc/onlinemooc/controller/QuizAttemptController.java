package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.PeerReviewRequest;
import com.mooc.onlinemooc.dto.PeerReviewResponse;
import com.mooc.onlinemooc.dto.QuizAttemptGradeRequest;
import com.mooc.onlinemooc.dto.QuizAttemptResponse;
import com.mooc.onlinemooc.dto.QuizAttemptResultResponse;
import com.mooc.onlinemooc.dto.QuizAttemptStartRequest;
import com.mooc.onlinemooc.dto.QuizAttemptStartResponse;
import com.mooc.onlinemooc.dto.QuizAttemptSubmitRequest;
import com.mooc.onlinemooc.service.QuizAttemptService;
import com.mooc.onlinemooc.service.QuizGradingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz-attempts")
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;
    private final QuizGradingService quizGradingService;

    public QuizAttemptController(
            QuizAttemptService quizAttemptService,
            QuizGradingService quizGradingService) {
        this.quizAttemptService = quizAttemptService;
        this.quizGradingService = quizGradingService;
    }

    // Get all quiz attempts
    @GetMapping
    public ResponseEntity<List<QuizAttemptResponse>> getAllAttempts() {
        return ResponseEntity.ok(
                quizAttemptService.getAllAttempts());
    }

    // Get quiz attempt by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuizAttemptResponse> getAttemptById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                quizAttemptService.getAttemptById(id));
    }

    // Get all attempts of a quiz
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuizAttemptResponse>> getAttemptsByQuiz(
            @PathVariable Long quizId) {
        return ResponseEntity.ok(
                quizAttemptService.getAttemptsByQuiz(quizId));
    }

    // Get all attempts of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<QuizAttemptResponse>> getAttemptsByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(
                quizAttemptService.getAttemptsByStudent(studentId));
    }

    // Open an attempt; the student, the paper and the deadline are decided
    // by the server
    @PostMapping
    public ResponseEntity<QuizAttemptStartResponse> startAttempt(
            @RequestBody QuizAttemptStartRequest request) {
        QuizAttemptStartResponse startedAttempt =
                quizGradingService.startAttempt(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(startedAttempt);
    }

    // Submit an attempt for grading; the body carries answers, never a score
    @PutMapping("/{id}/submit")
    public ResponseEntity<QuizAttemptResultResponse> submitAttempt(
            @PathVariable Long id,
            @RequestBody QuizAttemptSubmitRequest request) {
        return ResponseEntity.ok(
                quizGradingService.submitAttempt(id, request));
    }

    // Get the graded result of an attempt
    @GetMapping("/{id}/result")
    public ResponseEntity<QuizAttemptResultResponse> getAttemptResult(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                quizGradingService.getAttemptResult(id));
    }

    // Grade the written answers of an attempt
    @PutMapping("/{id}/grade")
    public ResponseEntity<QuizAttemptResultResponse> gradeManually(
            @PathVariable Long id,
            @RequestBody QuizAttemptGradeRequest request) {
        return ResponseEntity.ok(
                quizGradingService.gradeManually(id, request));
    }

    // Hand one written answer of an attempt to a peer reviewer
    @PostMapping("/{id}/peer-reviews")
    public ResponseEntity<PeerReviewResponse> assignPeerReview(
            @PathVariable Long id,
            @RequestBody PeerReviewRequest request) {
        PeerReviewResponse review =
                quizGradingService.assignPeerReview(id, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(review);
    }

    // Delete a quiz attempt with its answers and peer reviews
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttempt(
            @PathVariable Long id) {
        quizAttemptService.deleteAttempt(id);
        return ResponseEntity.noContent().build();
    }
}
