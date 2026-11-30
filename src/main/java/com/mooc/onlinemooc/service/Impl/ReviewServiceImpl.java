package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Review;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.ReviewRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.ReviewService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final AuditLogService auditLogService;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            AuditLogService auditLogService) {
        this.reviewRepository = reviewRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Review not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByCourse(Long courseId) {
        return reviewRepository
                .findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByStudent(Long studentId) {
        return reviewRepository.findByStudentId(studentId);
    }

    @Override
    public Review createReview(Review review) {
        Review savedReview = reviewRepository.save(review);

        auditLogService.record(
                "REVIEW_SUBMITTED",
                "Review",
                savedReview.getId(),
                "course=" + savedReview.getCourse().getId()
                        + ", student="
                        + savedReview.getStudent().getId()
                        + ", rating=" + savedReview.getRating());

        return savedReview;
    }

    @Override
    public Review updateReview(
            Long id,
            Review updatedReview) {
        Review existingReview = getReviewById(id);

        Integer previousRating = existingReview.getRating();

        if (updatedReview.getRating() != null) {
            existingReview.setRating(updatedReview.getRating());
        }

        existingReview.setComment(updatedReview.getComment());

        Review savedReview = reviewRepository.save(existingReview);

        auditLogService.record(
                "REVIEW_UPDATED",
                "Review",
                savedReview.getId(),
                "course=" + savedReview.getCourse().getId()
                        + ", student="
                        + savedReview.getStudent().getId()
                        + ", rating " + previousRating + " -> "
                        + savedReview.getRating());

        return savedReview;
    }

    @Override
    public void deleteReview(Long id) {
        Review review = getReviewById(id);

        String details = "course=" + review.getCourse().getId()
                + ", student=" + review.getStudent().getId()
                + ", rating=" + review.getRating();

        reviewRepository.delete(review);

        auditLogService.record(
                "REVIEW_DELETED",
                "Review",
                id,
                details);
    }
}
