package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.QuestionOption;
import com.mooc.onlinemooc.service.QuestionOptionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question-options")
public class QuestionOptionController {

    private final QuestionOptionService questionOptionService;

    public QuestionOptionController(
            QuestionOptionService questionOptionService) {
        this.questionOptionService = questionOptionService;
    }

    // Get all question options
    @GetMapping
    public ResponseEntity<List<QuestionOption>> getAllOptions() {
        return ResponseEntity.ok(
                questionOptionService.getAllOptions());
    }

    // Get question option by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuestionOption> getOptionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                questionOptionService.getOptionById(id));
    }

    // Get all options of a question
    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<QuestionOption>> getOptionsByQuestion(
            @PathVariable Long questionId) {
        return ResponseEntity.ok(
                questionOptionService.getOptionsByQuestion(questionId));
    }

    // Create a question option
    @PostMapping
    public ResponseEntity<QuestionOption> createOption(
            @RequestBody QuestionOption option) {
        QuestionOption createdOption =
                questionOptionService.createOption(option);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdOption);
    }

    // Update a question option
    @PutMapping("/{id}")
    public ResponseEntity<QuestionOption> updateOption(
            @PathVariable Long id,
            @RequestBody QuestionOption option) {
        return ResponseEntity.ok(
                questionOptionService.updateOption(id, option));
    }

    // Delete a question option
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOption(
            @PathVariable Long id) {
        questionOptionService.deleteOption(id);
        return ResponseEntity.noContent().build();
    }
}
