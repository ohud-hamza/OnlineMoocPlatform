package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.EnrollmentHistoryResponse;
import com.mooc.onlinemooc.dto.EnrollmentTransitionResponse;
import com.mooc.onlinemooc.entity.AuditLog;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.EnrollmentHistoryService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnrollmentHistoryServiceImpl
        implements EnrollmentHistoryService {

    // The entity type the enrollment module writes its audit rows under
    private static final String AUDIT_ENTITY_TYPE = "Enrollment";

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public EnrollmentHistoryServiceImpl(
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentHistoryResponse> getStudentHistory(
            Long studentId) {

        if (studentId == null) {
            throw new IllegalArgumentException("A student id is required");
        }

        if (!userRepository.existsById(studentId)) {
            throw new NotFoundException("User not found: " + studentId);
        }

        return enrollmentRepository
                .findByUserIdOrderByEnrolledAtDesc(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // The audit rows are read straight from the log, so the trail of an
    // enrollment that has already been cancelled is still readable
    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentTransitionResponse> getEnrollmentTransitions(
            Long enrollmentId) {

        if (enrollmentId == null) {
            throw new IllegalArgumentException(
                    "An enrollment id is required");
        }

        return auditLogService
                .getLogsByEntity(AUDIT_ENTITY_TYPE, enrollmentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private EnrollmentHistoryResponse toResponse(
            Enrollment enrollment) {
        return new EnrollmentHistoryResponse(
                enrollment.getId(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt(),
                enrollment.getCompletedAt());
    }

    private EnrollmentTransitionResponse toResponse(AuditLog log) {
        return new EnrollmentTransitionResponse(
                log.getId(),
                log.getAction(),
                log.getDetails(),
                log.getUser() == null ? null : log.getUser().getEmail(),
                log.getCreatedAt());
    }
}
