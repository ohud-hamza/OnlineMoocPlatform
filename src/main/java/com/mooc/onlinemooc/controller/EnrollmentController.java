package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.AdminEnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentHistoryResponse;
import com.mooc.onlinemooc.dto.EnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentResponse;
import com.mooc.onlinemooc.dto.EnrollmentTransitionResponse;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.service.EnrollmentExportService;
import com.mooc.onlinemooc.service.EnrollmentHistoryService;
import com.mooc.onlinemooc.service.EnrollmentService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final EnrollmentHistoryService enrollmentHistoryService;
    private final EnrollmentExportService enrollmentExportService;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            EnrollmentHistoryService enrollmentHistoryService,
            EnrollmentExportService enrollmentExportService) {
        this.enrollmentService = enrollmentService;
        this.enrollmentHistoryService = enrollmentHistoryService;
        this.enrollmentExportService = enrollmentExportService;
    }

    // Get all enrollments
    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>> getAllEnrollments() {
        return ResponseEntity.ok(
                enrollmentService.getAllEnrollments());
    }

    // Get enrollment by ID
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                enrollmentService.getEnrollmentById(id));
    }

    // The signed-in student takes a seat; a paid course needs the order
    // that carries its completed payment
    @PostMapping
    public ResponseEntity<EnrollmentResponse> enrollStudent(
            @RequestBody EnrollmentRequest request) {
        EnrollmentResponse createdEnrollment =
                enrollmentService.enrollStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdEnrollment);
    }

    // Cancel an enrollment
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelEnrollment(
            @PathVariable Long id) {
        enrollmentService.cancelEnrollment(id);
        return ResponseEntity.noContent().build();
    }

    // The administrative register: a page of enrollments filtered by
    // student, by course and by status; every filter is optional
    @GetMapping("/admin")
    public ResponseEntity<Page<EnrollmentResponse>> searchEnrollments(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) EnrollmentStatus status,
            @PageableDefault(size = 20, sort = "id",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
                enrollmentService.searchEnrollments(
                        studentId,
                        courseId,
                        status,
                        pageable));
    }

    // Grant a student a seat without a checkout; the prerequisites and the
    // payment are deliberately skipped, the note lands in the audit trail
    @PostMapping("/admin")
    public ResponseEntity<EnrollmentResponse> enrollStudentManually(
            @RequestBody AdminEnrollmentRequest request) {
        EnrollmentResponse createdEnrollment =
                enrollmentService.enrollStudentManually(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdEnrollment);
    }

    // The seats one student holds, newest first
    @GetMapping("/admin/students/{studentId}/history")
    public ResponseEntity<List<EnrollmentHistoryResponse>> getStudentHistory(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                enrollmentHistoryService.getStudentHistory(studentId));
    }

    // The audited transitions of one enrollment; the trail survives the
    // cancellation that deletes the row
    @GetMapping("/admin/{enrollmentId}/transitions")
    public ResponseEntity<List<EnrollmentTransitionResponse>>
            getEnrollmentTransitions(
                    @PathVariable Long enrollmentId) {

        return ResponseEntity.ok(
                enrollmentHistoryService.getEnrollmentTransitions(
                        enrollmentId));
    }

    // The whole register as a CSV file an administrator can open in a
    // spreadsheet
    @GetMapping("/admin/export")
    public ResponseEntity<byte[]> exportEnrollments() {
        byte[] csv = enrollmentExportService
                .exportEnrollmentsAsCsv()
                .getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"enrollments.csv\"")
                .contentType(MediaType.parseMediaType(
                        "text/csv;charset=UTF-8"))
                .body(csv);
    }
}
