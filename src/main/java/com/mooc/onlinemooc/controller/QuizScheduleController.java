package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.QuizScheduleRequest;
import com.mooc.onlinemooc.dto.QuizScheduleResponse;
import com.mooc.onlinemooc.dto.QuizScheduleUpdateRequest;
import com.mooc.onlinemooc.service.QuizScheduleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz-schedules")
public class QuizScheduleController {

    private final QuizScheduleService quizScheduleService;

    public QuizScheduleController(
            QuizScheduleService quizScheduleService) {
        this.quizScheduleService = quizScheduleService;
    }

    // Get a window by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuizScheduleResponse> getScheduleById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                quizScheduleService.getScheduleById(id));
    }

    // Get the windows of a quiz
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuizScheduleResponse>> getSchedulesByQuiz(
            @PathVariable Long quizId) {
        return ResponseEntity.ok(
                quizScheduleService.getSchedulesByQuiz(quizId));
    }

    // Publish a window in which the quiz accepts attempts
    @PostMapping
    public ResponseEntity<QuizScheduleResponse> createSchedule(
            @RequestBody QuizScheduleRequest request) {
        QuizScheduleResponse createdSchedule =
                quizScheduleService.createSchedule(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdSchedule);
    }

    // Move a published window
    @PutMapping("/{id}")
    public ResponseEntity<QuizScheduleResponse> updateSchedule(
            @PathVariable Long id,
            @RequestBody QuizScheduleUpdateRequest request) {
        return ResponseEntity.ok(
                quizScheduleService.updateSchedule(id, request));
    }

    // Remove a published window
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long id) {
        quizScheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
