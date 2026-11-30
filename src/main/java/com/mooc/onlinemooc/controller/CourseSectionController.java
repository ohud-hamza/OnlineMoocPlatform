package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.CourseSection;
import com.mooc.onlinemooc.service.CourseSectionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sections")
public class CourseSectionController {

    private final CourseSectionService courseSectionService;

    public CourseSectionController(
            CourseSectionService courseSectionService) {
        this.courseSectionService = courseSectionService;
    }

    // Get all sections
    @GetMapping
    public ResponseEntity<List<CourseSection>> getAllSections() {
        return ResponseEntity.ok(
                courseSectionService.getAllSections());
    }

    // Get section by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseSection> getSectionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                courseSectionService.getSectionById(id));
    }

    // Get all sections of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseSection>> getSectionsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                courseSectionService.getSectionsByCourse(courseId));
    }

    // Create a section
    @PostMapping
    public ResponseEntity<CourseSection> createSection(
            @RequestBody CourseSection section) {
        CourseSection createdSection =
                courseSectionService.createSection(section);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdSection);
    }

    // Update a section
    @PutMapping("/{id}")
    public ResponseEntity<CourseSection> updateSection(
            @PathVariable Long id,
            @RequestBody CourseSection section) {
        return ResponseEntity.ok(
                courseSectionService.updateSection(id, section));
    }

    // Delete a section
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSection(
            @PathVariable Long id) {
        courseSectionService.deleteSection(id);
        return ResponseEntity.noContent().build();
    }
}
