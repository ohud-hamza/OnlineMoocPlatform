package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.SubmissionGradeRequest;
import com.mooc.onlinemooc.dto.SubmissionRequest;
import com.mooc.onlinemooc.entity.Submission;
import com.mooc.onlinemooc.service.SubmissionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(
            SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    // Get all submissions
    @GetMapping
    public ResponseEntity<List<Submission>> getAllSubmissions() {
        return ResponseEntity.ok(
                submissionService.getAllSubmissions());
    }

    // Get submission by ID
    @GetMapping("/{id}")
    public ResponseEntity<Submission> getSubmissionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                submissionService.getSubmissionById(id));
    }

    // Get all submissions of an assignment
    @GetMapping("/assignment/{assignmentId}")
    public ResponseEntity<List<Submission>> getSubmissionsByAssignment(
            @PathVariable Long assignmentId) {
        return ResponseEntity.ok(
                submissionService.getSubmissionsByAssignment(
                        assignmentId));
    }

    // Get all submissions of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Submission>> getSubmissionsByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(
                submissionService.getSubmissionsByStudent(studentId));
    }

    // Submit an assignment; the student is the signed-in account
    @PostMapping
    public ResponseEntity<Submission> submitAssignment(
            @RequestBody SubmissionRequest request) {
        Submission createdSubmission =
                submissionService.submitAssignment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdSubmission);
    }

    // Grade a submission; the marker is the signed-in account
    @PutMapping("/{id}/grade")
    public ResponseEntity<Submission> gradeSubmission(
            @PathVariable Long id,
            @RequestBody SubmissionGradeRequest request) {
        return ResponseEntity.ok(
                submissionService.gradeSubmission(id, request));
    }

    // Delete a submission
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubmission(
            @PathVariable Long id) {
        submissionService.deleteSubmission(id);
        return ResponseEntity.noContent().build();
    }
}
