package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.DiscussionReply;
import com.mooc.onlinemooc.service.DiscussionReplyService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/discussion-replies")
public class DiscussionReplyController {

    private final DiscussionReplyService discussionReplyService;

    public DiscussionReplyController(
            DiscussionReplyService discussionReplyService) {
        this.discussionReplyService = discussionReplyService;
    }

    // Get all discussion replies
    @GetMapping
    public ResponseEntity<List<DiscussionReply>> getAllReplies() {
        return ResponseEntity.ok(
                discussionReplyService.getAllReplies());
    }

    // Get discussion reply by ID
    @GetMapping("/{id}")
    public ResponseEntity<DiscussionReply> getReplyById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                discussionReplyService.getReplyById(id));
    }

    // Get all replies of a discussion, oldest first
    @GetMapping("/discussion/{discussionId}")
    public ResponseEntity<List<DiscussionReply>> getRepliesByDiscussion(
            @PathVariable Long discussionId) {
        return ResponseEntity.ok(
                discussionReplyService.getRepliesByDiscussion(
                        discussionId));
    }

    // Get all replies written by an author
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<DiscussionReply>> getRepliesByAuthor(
            @PathVariable Long authorId) {
        return ResponseEntity.ok(
                discussionReplyService.getRepliesByAuthor(authorId));
    }

    // Create a discussion reply
    @PostMapping
    public ResponseEntity<DiscussionReply> createReply(
            @RequestBody DiscussionReply reply) {
        DiscussionReply createdReply =
                discussionReplyService.createReply(reply);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdReply);
    }

    // Update a discussion reply
    @PutMapping("/{id}")
    public ResponseEntity<DiscussionReply> updateReply(
            @PathVariable Long id,
            @RequestBody DiscussionReply reply) {
        return ResponseEntity.ok(
                discussionReplyService.updateReply(id, reply));
    }

    // Delete a discussion reply
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReply(
            @PathVariable Long id) {
        discussionReplyService.deleteReply(id);
        return ResponseEntity.noContent().build();
    }
}
