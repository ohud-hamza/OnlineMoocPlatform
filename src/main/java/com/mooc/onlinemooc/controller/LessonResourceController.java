package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.LessonResource;
import com.mooc.onlinemooc.service.LessonResourceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lesson-resources")
public class LessonResourceController {

    private final LessonResourceService lessonResourceService;

    public LessonResourceController(
            LessonResourceService lessonResourceService) {
        this.lessonResourceService = lessonResourceService;
    }

    // Get all lesson resources
    @GetMapping
    public ResponseEntity<List<LessonResource>> getAllResources() {
        return ResponseEntity.ok(
                lessonResourceService.getAllResources());
    }

    // Get lesson resource by ID
    @GetMapping("/{id}")
    public ResponseEntity<LessonResource> getResourceById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                lessonResourceService.getResourceById(id));
    }

    // Get all resources of a lesson
    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<LessonResource>> getResourcesByLesson(
            @PathVariable Long lessonId) {
        return ResponseEntity.ok(
                lessonResourceService.getResourcesByLesson(lessonId));
    }

    // Create a lesson resource
    @PostMapping
    public ResponseEntity<LessonResource> createResource(
            @RequestBody LessonResource resource) {
        LessonResource createdResource =
                lessonResourceService.createResource(resource);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdResource);
    }

    // Update a lesson resource
    @PutMapping("/{id}")
    public ResponseEntity<LessonResource> updateResource(
            @PathVariable Long id,
            @RequestBody LessonResource resource) {
        return ResponseEntity.ok(
                lessonResourceService.updateResource(id, resource));
    }

    // Delete a lesson resource
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(
            @PathVariable Long id) {
        lessonResourceService.deleteResource(id);
        return ResponseEntity.noContent().build();
    }
}
