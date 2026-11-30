package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.EnrollmentHistoryResponse;
import com.mooc.onlinemooc.dto.EnrollmentTransitionResponse;

import java.util.List;

public interface EnrollmentHistoryService {

    // Every seat a student currently holds, newest one first
    List<EnrollmentHistoryResponse> getStudentHistory(Long studentId);

    // The audited transitions of one enrollment, newest one first
    List<EnrollmentTransitionResponse> getEnrollmentTransitions(
            Long enrollmentId);
}
