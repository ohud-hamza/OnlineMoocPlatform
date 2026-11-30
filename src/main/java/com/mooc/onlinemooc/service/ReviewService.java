package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Review;

import java.util.List;

public interface ReviewService {

    Review getReviewById(Long id);

    List<Review> getAllReviews();

    List<Review> getReviewsByCourse(Long courseId);

    List<Review> getReviewsByStudent(Long studentId);

    Review createReview(Review review);

    Review updateReview(
            Long id,
            Review updatedReview);

    void deleteReview(Long id);
}
