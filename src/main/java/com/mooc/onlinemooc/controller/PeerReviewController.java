package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.PeerReviewResponse;
import com.mooc.onlinemooc.dto.PeerReviewSubmitRequest;
import com.mooc.onlinemooc.service.QuizGradingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/peer-reviews")
public class PeerReviewController {

    private final QuizGradingService quizGradingService;

    public PeerReviewController(
            QuizGradingService quizGradingService) {
        this.quizGradingService = quizGradingService;
    }

    // Get the reviews assigned to one reviewer
    @GetMapping("/reviewer/{reviewerId}")
    public ResponseEntity<List<PeerReviewResponse>> getReviewsForReviewer(
            @PathVariable Long reviewerId) {
        return ResponseEntity.ok(
                quizGradingService.getPeerReviewsForReviewer(
                        reviewerId));
    }

    // Complete a peer review with the marks and a remark
    @PutMapping("/{id}")
    public ResponseEntity<PeerReviewResponse> submitPeerReview(
            @PathVariable Long id,
            @RequestBody PeerReviewSubmitRequest request) {
        return ResponseEntity.ok(
                quizGradingService.submitPeerReview(id, request));
    }
}
