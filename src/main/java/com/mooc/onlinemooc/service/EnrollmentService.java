package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.AdminEnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentResponse;
import com.mooc.onlinemooc.entity.EnrollmentStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EnrollmentService {

    EnrollmentResponse getEnrollmentById(Long id);

    List<EnrollmentResponse> getAllEnrollments();

    Page<EnrollmentResponse> searchEnrollments(
            Long studentId,
            Long courseId,
            EnrollmentStatus status,
            Pageable pageable);

    // The signed-in student takes a seat in a course
    EnrollmentResponse enrollStudent(EnrollmentRequest request);

    // An administrator grants a seat without a checkout
    EnrollmentResponse enrollStudentManually(
            AdminEnrollmentRequest request);

    void cancelEnrollment(Long id);
}
