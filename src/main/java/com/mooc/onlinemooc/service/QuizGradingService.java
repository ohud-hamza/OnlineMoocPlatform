package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.PeerReviewRequest;
import com.mooc.onlinemooc.dto.PeerReviewResponse;
import com.mooc.onlinemooc.dto.PeerReviewSubmitRequest;
import com.mooc.onlinemooc.dto.QuizAttemptGradeRequest;
import com.mooc.onlinemooc.dto.QuizAttemptResultResponse;
import com.mooc.onlinemooc.dto.QuizAttemptStartRequest;
import com.mooc.onlinemooc.dto.QuizAttemptStartResponse;
import com.mooc.onlinemooc.dto.QuizAttemptSubmitRequest;

import java.util.List;

/**
 * Owns the lifecycle of a quiz attempt: opening it against the schedule and
 * the attempt budget, fixing the paper, grading it on the server and handing
 * the written answers to a human or to a peer. No score ever arrives from the
 * caller, it is always derived from the stored answers.
 */
public interface QuizGradingService {

    QuizAttemptStartResponse startAttempt(
            QuizAttemptStartRequest request);

    QuizAttemptResultResponse submitAttempt(
            Long attemptId,
            QuizAttemptSubmitRequest request);

    QuizAttemptResultResponse getAttemptResult(Long attemptId);

    QuizAttemptResultResponse gradeManually(
            Long attemptId,
            QuizAttemptGradeRequest request);

    PeerReviewResponse assignPeerReview(
            Long attemptId,
            PeerReviewRequest request);

    List<PeerReviewResponse> getPeerReviewsForReviewer(
            Long reviewerId);

    PeerReviewResponse submitPeerReview(
            Long reviewId,
            PeerReviewSubmitRequest request);
}
