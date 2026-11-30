package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.InstructorApprovalHistory;
import com.mooc.onlinemooc.entity.InstructorApprovalStatus;
import com.mooc.onlinemooc.entity.InstructorProfile;
import com.mooc.onlinemooc.service.InstructorApprovalService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instructor-applications")
public class InstructorApplicationController {

    private final InstructorApprovalService instructorApprovalService;

    public InstructorApplicationController(
            InstructorApprovalService instructorApprovalService) {
        this.instructorApprovalService = instructorApprovalService;
    }

    // Get all instructor applications, optionally filtered by status
    @GetMapping
    public ResponseEntity<Page<InstructorProfile>> getApplications(
            @RequestParam(required = false) InstructorApprovalStatus status,
            @PageableDefault(size = 20, sort = "id",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(
                instructorApprovalService.getApplications(status, pageable));
    }

    // Get the instructor applications waiting for a review
    @GetMapping("/pending")
    public ResponseEntity<List<InstructorProfile>> getPendingApplications() {
        return ResponseEntity.ok(
                instructorApprovalService.getPendingApplications());
    }

    // Get instructor application by ID
    @GetMapping("/{id}")
    public ResponseEntity<InstructorProfile> getApplicationById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorApprovalService.getApplicationById(id));
    }

    // Get all instructor applications with an approval status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<InstructorProfile>> getApplicationsByStatus(
            @PathVariable InstructorApprovalStatus status) {
        return ResponseEntity.ok(
                instructorApprovalService.getApplicationsByStatus(status));
    }

    // Get the approval history of an instructor application
    @GetMapping("/{id}/history")
    public ResponseEntity<List<InstructorApprovalHistory>> getApprovalHistory(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorApprovalService.getApprovalHistory(id));
    }

    // Apply for the instructor role as the signed-in user
    @PostMapping("/apply")
    public ResponseEntity<InstructorProfile> applyForInstructor() {
        InstructorProfile createdApplication =
                instructorApprovalService.applyForInstructor();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdApplication);
    }

    // Submit an instructor application
    @PostMapping
    public ResponseEntity<InstructorProfile> submitApplication(
            @RequestBody InstructorProfile application) {
        InstructorProfile createdApplication =
                instructorApprovalService.submitApplication(application);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdApplication);
    }

    // Approve an instructor application
    @PutMapping("/{id}/approve")
    public ResponseEntity<InstructorProfile> approveApplication(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorApprovalService.approveInstructor(id));
    }

    // Reject an instructor application, the reason is kept with the decision
    @PutMapping("/{id}/reject")
    public ResponseEntity<InstructorProfile> rejectApplication(
            @PathVariable Long id,
            @RequestBody(required = false) InstructorProfile decision) {
        return ResponseEntity.ok(
                instructorApprovalService.rejectInstructor(
                        id,
                        decision == null
                                ? null
                                : decision.getRejectionReason()));
    }

    // Resubmit a rejected instructor application
    @PutMapping("/{id}/resubmit")
    public ResponseEntity<InstructorProfile> resubmitApplication(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorApprovalService.resubmitApplication(id));
    }
}
