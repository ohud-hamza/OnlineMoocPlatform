package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Payment;
import com.mooc.onlinemooc.entity.PaymentStatus;
import com.mooc.onlinemooc.service.PaymentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Get all payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                paymentService.getPaymentById(id));
    }

    // Get all payments of an order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrder(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(
                paymentService.getPaymentsByOrder(orderId));
    }

    // Get all payments with a status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Payment>> getPaymentsByStatus(
            @PathVariable PaymentStatus status) {
        return ResponseEntity.ok(
                paymentService.getPaymentsByStatus(status));
    }

    // Create a payment
    @PostMapping
    public ResponseEntity<Payment> createPayment(
            @RequestBody Payment payment) {
        Payment createdPayment =
                paymentService.createPayment(payment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdPayment);
    }

    // Update a payment
    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(
            @PathVariable Long id,
            @RequestBody Payment payment) {
        return ResponseEntity.ok(
                paymentService.updatePayment(id, payment));
    }

    // Mark a payment as paid
    @PutMapping("/{id}/pay")
    public ResponseEntity<Payment> markPaid(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                paymentService.markPaid(id));
    }

    // Delete a payment
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(
            @PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.noContent().build();
    }
}
