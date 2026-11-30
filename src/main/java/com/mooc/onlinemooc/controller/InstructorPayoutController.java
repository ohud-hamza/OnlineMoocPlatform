package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.InstructorPayout;
import com.mooc.onlinemooc.service.InstructorPayoutService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instructor-payouts")
public class InstructorPayoutController {

    private final InstructorPayoutService instructorPayoutService;

    public InstructorPayoutController(
            InstructorPayoutService instructorPayoutService) {
        this.instructorPayoutService = instructorPayoutService;
    }

    // Get all payouts
    @GetMapping
    public ResponseEntity<List<InstructorPayout>> getAllPayouts() {
        return ResponseEntity.ok(
                instructorPayoutService.getAllPayouts());
    }

    // Get payout by ID
    @GetMapping("/{id}")
    public ResponseEntity<InstructorPayout> getPayoutById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorPayoutService.getPayoutById(id));
    }

    // Get all payouts of an instructor
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<InstructorPayout>> getPayoutsByInstructor(
            @PathVariable Long instructorId) {
        return ResponseEntity.ok(
                instructorPayoutService.getPayoutsByInstructor(
                        instructorId));
    }

    // Get all payouts with a status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<InstructorPayout>> getPayoutsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(
                instructorPayoutService.getPayoutsByStatus(status));
    }

    // Create a payout
    @PostMapping
    public ResponseEntity<InstructorPayout> createPayout(
            @RequestBody InstructorPayout payout) {
        InstructorPayout createdPayout =
                instructorPayoutService.createPayout(payout);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdPayout);
    }

    // Update a payout
    @PutMapping("/{id}")
    public ResponseEntity<InstructorPayout> updatePayout(
            @PathVariable Long id,
            @RequestBody InstructorPayout payout) {
        return ResponseEntity.ok(
                instructorPayoutService.updatePayout(id, payout));
    }

    // Mark a payout as paid
    @PutMapping("/{id}/pay")
    public ResponseEntity<InstructorPayout> markPaid(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                instructorPayoutService.markPaid(id));
    }

    // Delete a payout
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayout(
            @PathVariable Long id) {
        instructorPayoutService.deletePayout(id);
        return ResponseEntity.noContent().build();
    }
}
