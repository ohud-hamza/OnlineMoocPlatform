package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.CoursePackageItemRequest;
import com.mooc.onlinemooc.dto.CoursePackageItemResponse;
import com.mooc.onlinemooc.dto.CoursePackageRequest;
import com.mooc.onlinemooc.dto.CoursePackageResponse;
import com.mooc.onlinemooc.dto.CoursePackageUpdateRequest;
import com.mooc.onlinemooc.service.CoursePackageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course-packages")
public class CoursePackageController {

    private final CoursePackageService coursePackageService;

    public CoursePackageController(
            CoursePackageService coursePackageService) {
        this.coursePackageService = coursePackageService;
    }

    // Get all course packages
    @GetMapping
    public ResponseEntity<List<CoursePackageResponse>> getAllPackages() {
        return ResponseEntity.ok(
                coursePackageService.getAllPackages());
    }

    // Get course package by ID
    @GetMapping("/{id}")
    public ResponseEntity<CoursePackageResponse> getPackageById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                coursePackageService.getPackageById(id));
    }

    // Get the packages offered by an instructor
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<CoursePackageResponse>> getPackagesByInstructor(
            @PathVariable Long instructorId) {
        return ResponseEntity.ok(
                coursePackageService.getPackagesByInstructor(
                        instructorId));
    }

    // Get the courses bundled in a package
    @GetMapping("/{id}/items")
    public ResponseEntity<List<CoursePackageItemResponse>> getPackageItems(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                coursePackageService.getPackageItems(id));
    }

    // Create a course package
    @PostMapping
    public ResponseEntity<CoursePackageResponse> createPackage(
            @RequestBody CoursePackageRequest request) {
        CoursePackageResponse createdPackage =
                coursePackageService.createPackage(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdPackage);
    }

    // Update a course package
    @PutMapping("/{id}")
    public ResponseEntity<CoursePackageResponse> updatePackage(
            @PathVariable Long id,
            @RequestBody CoursePackageUpdateRequest request) {
        return ResponseEntity.ok(
                coursePackageService.updatePackage(id, request));
    }

    // Publish a course package
    @PutMapping("/{id}/publish")
    public ResponseEntity<CoursePackageResponse> publishPackage(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                coursePackageService.publishPackage(id));
    }

    // Add a course to a package
    @PostMapping("/{id}/items")
    public ResponseEntity<CoursePackageItemResponse> addCourseToPackage(
            @PathVariable Long id,
            @RequestBody CoursePackageItemRequest request) {
        CoursePackageItemResponse item =
                coursePackageService.addCourseToPackage(id, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(item);
    }

    // Remove a course from a package
    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> removeCourseFromPackage(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        coursePackageService.removeCourseFromPackage(id, itemId);
        return ResponseEntity.noContent().build();
    }

    // Delete a course package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(
            @PathVariable Long id) {
        coursePackageService.deletePackage(id);
        return ResponseEntity.noContent().build();
    }
}
