package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Refund;
import com.mooc.onlinemooc.service.RefundService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    // Get all refunds
    @GetMapping
    public ResponseEntity<List<Refund>> getAllRefunds() {
        return ResponseEntity.ok(
                refundService.getAllRefunds());
    }

    // Get refund by ID
    @GetMapping("/{id}")
    public ResponseEntity<Refund> getRefundById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                refundService.getRefundById(id));
    }

    // Get all refunds of a payment
    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<Refund>> getRefundsByPayment(
            @PathVariable Long paymentId) {
        return ResponseEntity.ok(
                refundService.getRefundsByPayment(paymentId));
    }

    // Get all refunds with a status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Refund>> getRefundsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(
                refundService.getRefundsByStatus(status));
    }

    // Create a refund
    @PostMapping
    public ResponseEntity<Refund> createRefund(
            @RequestBody Refund refund) {
        Refund createdRefund =
                refundService.createRefund(refund);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdRefund);
    }

    // Update a refund
    @PutMapping("/{id}")
    public ResponseEntity<Refund> updateRefund(
            @PathVariable Long id,
            @RequestBody Refund refund) {
        return ResponseEntity.ok(
                refundService.updateRefund(id, refund));
    }

    // Process a refund
    @PutMapping("/{id}/process")
    public ResponseEntity<Refund> processRefund(
            @PathVariable Long id,
            @RequestBody Refund refund) {
        return ResponseEntity.ok(
                refundService.processRefund(id, refund));
    }

    // Delete a refund
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRefund(
            @PathVariable Long id) {
        refundService.deleteRefund(id);
        return ResponseEntity.noContent().build();
    }
}
