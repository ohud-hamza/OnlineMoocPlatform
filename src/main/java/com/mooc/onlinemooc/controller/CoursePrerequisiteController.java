package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.CoursePrerequisiteRequest;
import com.mooc.onlinemooc.dto.CoursePrerequisiteResponse;
import com.mooc.onlinemooc.service.CoursePrerequisiteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course-prerequisites")
public class CoursePrerequisiteController {

    private final CoursePrerequisiteService coursePrerequisiteService;

    public CoursePrerequisiteController(
            CoursePrerequisiteService coursePrerequisiteService) {
        this.coursePrerequisiteService = coursePrerequisiteService;
    }

    // Get prerequisite by ID
    @GetMapping("/{id}")
    public ResponseEntity<CoursePrerequisiteResponse> getPrerequisiteById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                coursePrerequisiteService.getPrerequisiteById(id));
    }

    // Get the prerequisites of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CoursePrerequisiteResponse>> getPrerequisitesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                coursePrerequisiteService.getPrerequisitesByCourse(
                        courseId));
    }

    // Add a prerequisite to a course
    @PostMapping
    public ResponseEntity<CoursePrerequisiteResponse> addPrerequisite(
            @RequestBody CoursePrerequisiteRequest request) {
        CoursePrerequisiteResponse prerequisite =
                coursePrerequisiteService.addPrerequisite(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prerequisite);
    }

    // Remove a prerequisite link
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removePrerequisite(
            @PathVariable Long id) {
        coursePrerequisiteService.removePrerequisite(id);
        return ResponseEntity.noContent().build();
    }
}
