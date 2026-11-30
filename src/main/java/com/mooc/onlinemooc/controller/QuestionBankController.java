package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.QuestionBankRequest;
import com.mooc.onlinemooc.dto.QuestionBankResponse;
import com.mooc.onlinemooc.dto.QuestionBankUpdateRequest;
import com.mooc.onlinemooc.service.QuestionBankService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question-banks")
public class QuestionBankController {

    private final QuestionBankService questionBankService;

    public QuestionBankController(
            QuestionBankService questionBankService) {
        this.questionBankService = questionBankService;
    }

    // Get a question bank by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuestionBankResponse> getBankById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                questionBankService.getBankById(id));
    }

    // Get the question banks of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<QuestionBankResponse>> getBanksByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                questionBankService.getBanksByCourse(courseId));
    }

    // Open a question bank on a course
    @PostMapping
    public ResponseEntity<QuestionBankResponse> createBank(
            @RequestBody QuestionBankRequest request) {
        QuestionBankResponse createdBank =
                questionBankService.createBank(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdBank);
    }

    // Rename a question bank
    @PutMapping("/{id}")
    public ResponseEntity<QuestionBankResponse> updateBank(
            @PathVariable Long id,
            @RequestBody QuestionBankUpdateRequest request) {
        return ResponseEntity.ok(
                questionBankService.updateBank(id, request));
    }

    // Delete a question bank, keeping the questions it pooled
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBank(
            @PathVariable Long id) {
        questionBankService.deleteBank(id);
        return ResponseEntity.noContent().build();
    }

    // Pool an existing question of the course in the bank
    @PutMapping("/{id}/questions/{questionId}")
    public ResponseEntity<QuestionBankResponse> attachQuestion(
            @PathVariable Long id,
            @PathVariable Long questionId) {
        return ResponseEntity.ok(
                questionBankService.attachQuestion(id, questionId));
    }

    // Take a question out of the bank
    @DeleteMapping("/{id}/questions/{questionId}")
    public ResponseEntity<QuestionBankResponse> detachQuestion(
            @PathVariable Long id,
            @PathVariable Long questionId) {
        return ResponseEntity.ok(
                questionBankService.detachQuestion(id, questionId));
    }
}
