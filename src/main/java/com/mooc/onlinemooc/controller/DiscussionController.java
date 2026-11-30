package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Discussion;
import com.mooc.onlinemooc.service.DiscussionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/discussions")
public class DiscussionController {

    private final DiscussionService discussionService;

    public DiscussionController(
            DiscussionService discussionService) {
        this.discussionService = discussionService;
    }

    // Get all discussions
    @GetMapping
    public ResponseEntity<List<Discussion>> getAllDiscussions() {
        return ResponseEntity.ok(
                discussionService.getAllDiscussions());
    }

    // Get discussion by ID
    @GetMapping("/{id}")
    public ResponseEntity<Discussion> getDiscussionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                discussionService.getDiscussionById(id));
    }

    // Get all discussions of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Discussion>> getDiscussionsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                discussionService.getDiscussionsByCourse(courseId));
    }

    // Get all discussions started by an author
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Discussion>> getDiscussionsByAuthor(
            @PathVariable Long authorId) {
        return ResponseEntity.ok(
                discussionService.getDiscussionsByAuthor(authorId));
    }

    // Create a discussion
    @PostMapping
    public ResponseEntity<Discussion> createDiscussion(
            @RequestBody Discussion discussion) {
        Discussion createdDiscussion =
                discussionService.createDiscussion(discussion);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdDiscussion);
    }

    // Update a discussion
    @PutMapping("/{id}")
    public ResponseEntity<Discussion> updateDiscussion(
            @PathVariable Long id,
            @RequestBody Discussion discussion) {
        return ResponseEntity.ok(
                discussionService.updateDiscussion(id, discussion));
    }

    // Delete a discussion
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiscussion(
            @PathVariable Long id) {
        discussionService.deleteDiscussion(id);
        return ResponseEntity.noContent().build();
    }
}
