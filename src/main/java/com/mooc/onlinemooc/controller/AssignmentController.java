package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Assignment;
import com.mooc.onlinemooc.service.AssignmentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(
            AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // Get all assignments
    @GetMapping
    public ResponseEntity<List<Assignment>> getAllAssignments() {
        return ResponseEntity.ok(
                assignmentService.getAllAssignments());
    }

    // Get assignment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Assignment> getAssignmentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentById(id));
    }

    // Get all assignments of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Assignment>> getAssignmentsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentsByCourse(courseId));
    }

    // Create an assignment
    @PostMapping
    public ResponseEntity<Assignment> createAssignment(
            @RequestBody Assignment assignment) {
        Assignment createdAssignment =
                assignmentService.createAssignment(assignment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdAssignment);
    }

    // Update an assignment
    @PutMapping("/{id}")
    public ResponseEntity<Assignment> updateAssignment(
            @PathVariable Long id,
            @RequestBody Assignment assignment) {
        return ResponseEntity.ok(
                assignmentService.updateAssignment(id, assignment));
    }

    // Delete an assignment
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
}
