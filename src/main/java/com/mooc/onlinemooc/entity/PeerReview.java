package com.mooc.onlinemooc.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One student's review of another student's free-text answer. The marks only
 * reach the answer once the review is completed, and the attempt is re-scored
 * from the averaged reviews so a single review cannot set a final grade.
 */
@Entity
@Table(
        name = "peer_reviews",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_peer_review_answer_reviewer",
                columnNames = {"answer_id", "reviewer_id"}
        )
)
public class PeerReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false)
    private QuizAnswer answer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PeerReviewStatus status = PeerReviewStatus.PENDING;

    @Column(precision = 8, scale = 2)
    private BigDecimal awardedMarks;

    @Lob
    private String comment;

    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    private LocalDateTime completedAt;

    @PrePersist
    protected void onAssign() {
        assignedAt = LocalDateTime.now();
    }


    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public QuizAnswer getAnswer() {
        return this.answer;
    }

    public void setAnswer(QuizAnswer answer) {
        this.answer = answer;
    }

    public User getReviewer() {
        return this.reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public PeerReviewStatus getStatus() {
        return this.status;
    }

    public void setStatus(PeerReviewStatus status) {
        this.status = status;
    }

    public BigDecimal getAwardedMarks() {
        return this.awardedMarks;
    }

    public void setAwardedMarks(BigDecimal awardedMarks) {
        this.awardedMarks = awardedMarks;
    }

    public String getComment() {
        return this.comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getAssignedAt() {
        return this.assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getCompletedAt() {
        return this.completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

}
