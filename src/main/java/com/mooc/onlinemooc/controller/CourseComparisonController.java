package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.CourseComparisonResponse;
import com.mooc.onlinemooc.service.CourseComparisonService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/course-comparison")
public class CourseComparisonController {

    private final CourseComparisonService courseComparisonService;

    public CourseComparisonController(
            CourseComparisonService courseComparisonService) {
        this.courseComparisonService = courseComparisonService;
    }

    // Compare two to five courses side by side
    @GetMapping
    public ResponseEntity<List<CourseComparisonResponse>> compareCourses(
            @RequestParam List<Long> ids) {
        return ResponseEntity.ok(
                courseComparisonService.compareCourses(ids));
    }
}
