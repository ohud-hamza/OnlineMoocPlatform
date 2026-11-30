package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.SubmissionGradeRequest;
import com.mooc.onlinemooc.dto.SubmissionRequest;
import com.mooc.onlinemooc.entity.Submission;

import java.util.List;

public interface SubmissionService {

    Submission getSubmissionById(Long id);

    List<Submission> getAllSubmissions();

    List<Submission> getSubmissionsByAssignment(Long assignmentId);

    List<Submission> getSubmissionsByStudent(Long studentId);

    Submission submitAssignment(SubmissionRequest request);

    Submission gradeSubmission(
            Long id,
            SubmissionGradeRequest request);

    void deleteSubmission(Long id);
}
