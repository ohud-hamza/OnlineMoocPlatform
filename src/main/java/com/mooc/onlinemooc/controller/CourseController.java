package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.service.CourseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // Get all courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(
                courseService.getAllCourses());
    }

    // Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                courseService.getCourseById(id));
    }

    // Create a course
    @PostMapping
    public ResponseEntity<Course> createCourse(
            @RequestBody Course course) {
        Course createdCourse =
                courseService.createCourse(course);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCourse);
    }

    // Update a course
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @RequestBody Course course) {
        return ResponseEntity.ok(
                courseService.updateCourse(id, course));
    }

    // Publish a course
    @PutMapping("/{id}/publish")
    public ResponseEntity<Course> publishCourse(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                courseService.publishCourse(id));
    }

    // Delete a course
    @DeleteMapping("/{id}")
    public String deleteCourse(
            @PathVariable Long id) {
        courseService.deleteCourse(id);
        return "Course deleted successfully.";
    }
}