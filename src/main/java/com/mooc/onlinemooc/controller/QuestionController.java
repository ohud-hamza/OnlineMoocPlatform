package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Question;
import com.mooc.onlinemooc.service.QuestionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Get all questions
    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(
                questionService.getAllQuestions());
    }

    // Get question by ID
    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                questionService.getQuestionById(id));
    }

    // Get all questions of a quiz
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<Question>> getQuestionsByQuiz(
            @PathVariable Long quizId) {
        return ResponseEntity.ok(
                questionService.getQuestionsByQuiz(quizId));
    }

    // Create a question
    @PostMapping
    public ResponseEntity<Question> createQuestion(
            @RequestBody Question question) {
        Question createdQuestion =
                questionService.createQuestion(question);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdQuestion);
    }

    // Update a question
    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(
            @PathVariable Long id,
            @RequestBody Question question) {
        return ResponseEntity.ok(
                questionService.updateQuestion(id, question));
    }

    // Delete a question
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
}
