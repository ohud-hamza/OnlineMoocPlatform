package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.PeerReview;
import com.mooc.onlinemooc.entity.PeerReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing PeerReview records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface PeerReviewRepository
        extends JpaRepository<PeerReview, Long> {

    List<PeerReview> findByReviewerIdOrderByAssignedAtDesc(
            Long reviewerId);

    List<PeerReview> findByAnswerId(Long answerId);

    List<PeerReview> findByAnswerIdAndStatus(
            Long answerId,
            PeerReviewStatus status);

    boolean existsByAnswerIdAndReviewerId(
            Long answerId,
            Long reviewerId);

    void deleteByAnswerIdIn(List<Long> answerIds);
}
