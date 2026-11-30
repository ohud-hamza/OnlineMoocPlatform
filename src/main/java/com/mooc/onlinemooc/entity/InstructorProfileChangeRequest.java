package com.mooc.onlinemooc.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "instructor_profile_change_requests")
public class InstructorProfileChangeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_profile_id", nullable = false)
    private InstructorProfile instructorProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_user_id")
    private User requestedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InstructorApprovalStatus status = InstructorApprovalStatus.PENDING;

    // A null pending value means the attribute is left unchanged
    @Column(length = 2000)
    private String pendingBiography;

    @Column(length = 255)
    private String pendingQualifications;

    @Column(length = 500)
    private String pendingProfilePictureUrl;

    @Column(length = 500)
    private String pendingQualificationDocumentUrl;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }


    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InstructorProfile getInstructorProfile() {
        return this.instructorProfile;
    }

    public void setInstructorProfile(InstructorProfile instructorProfile) {
        this.instructorProfile = instructorProfile;
    }

    public User getRequestedBy() {
        return this.requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public InstructorApprovalStatus getStatus() {
        return this.status;
    }

    public void setStatus(InstructorApprovalStatus status) {
        this.status = status;
    }

    public String getPendingBiography() {
        return this.pendingBiography;
    }

    public void setPendingBiography(String pendingBiography) {
        this.pendingBiography = pendingBiography;
    }

    public String getPendingQualifications() {
        return this.pendingQualifications;
    }

    public void setPendingQualifications(String pendingQualifications) {
        this.pendingQualifications = pendingQualifications;
    }

    public String getPendingProfilePictureUrl() {
        return this.pendingProfilePictureUrl;
    }

    public void setPendingProfilePictureUrl(String pendingProfilePictureUrl) {
        this.pendingProfilePictureUrl = pendingProfilePictureUrl;
    }

    public String getPendingQualificationDocumentUrl() {
        return this.pendingQualificationDocumentUrl;
    }

    public void setPendingQualificationDocumentUrl(
            String pendingQualificationDocumentUrl) {
        this.pendingQualificationDocumentUrl =
                pendingQualificationDocumentUrl;
    }

    public String getRejectionReason() {
        return this.rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getSubmittedAt() {
        return this.submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return this.reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public User getReviewedBy() {
        return this.reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

}
