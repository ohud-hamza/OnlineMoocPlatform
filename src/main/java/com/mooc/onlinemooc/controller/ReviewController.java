package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Review;
import com.mooc.onlinemooc.service.ReviewService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Get all reviews
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(
                reviewService.getAllReviews());
    }

    // Get review by ID
    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                reviewService.getReviewById(id));
    }

    // Get all reviews of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Review>> getReviewsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                reviewService.getReviewsByCourse(courseId));
    }

    // Get all reviews written by a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Review>> getReviewsByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(
                reviewService.getReviewsByStudent(studentId));
    }

    // Create a review
    @PostMapping
    public ResponseEntity<Review> createReview(
            @RequestBody Review review) {
        Review createdReview =
                reviewService.createReview(review);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdReview);
    }

    // Update a review
    @PutMapping("/{id}")
    public ResponseEntity<Review> updateReview(
            @PathVariable Long id,
            @RequestBody Review review) {
        return ResponseEntity.ok(
                reviewService.updateReview(id, review));
    }

    // Delete a review
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
