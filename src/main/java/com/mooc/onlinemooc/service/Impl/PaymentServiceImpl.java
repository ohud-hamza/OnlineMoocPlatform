package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Payment;
import com.mooc.onlinemooc.entity.PaymentStatus;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.PaymentRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.PaymentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final AuditLogService auditLogService;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            AuditLogService auditLogService) {
        this.paymentRepository = paymentRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Payment not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByOrder(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    @Override
    public Payment createPayment(Payment payment) {
        Payment savedPayment = paymentRepository.save(payment);

        auditLogService.record(
                "PAYMENT_CREATED",
                "Payment",
                savedPayment.getId(),
                "order=" + savedPayment.getOrder().getId()
                        + ", amount=" + savedPayment.getAmount()
                        + " " + savedPayment.getCurrency()
                        + ", status=" + savedPayment.getStatus());

        return savedPayment;
    }

    @Override
    public Payment updatePayment(
            Long id,
            Payment updatedPayment) {
        Payment existingPayment = getPaymentById(id);

        existingPayment.setProvider(updatedPayment.getProvider());
        existingPayment.setProviderReference(
                updatedPayment.getProviderReference());

        if (updatedPayment.getAmount() != null) {
            existingPayment.setAmount(
                    updatedPayment.getAmount());
        }

        if (updatedPayment.getCurrency() != null) {
            existingPayment.setCurrency(
                    updatedPayment.getCurrency());
        }

        if (updatedPayment.getStatus() != null) {
            existingPayment.setStatus(updatedPayment.getStatus());
        }

        if (updatedPayment.getPaidAt() != null) {
            existingPayment.setPaidAt(updatedPayment.getPaidAt());
        }

        Payment savedPayment =
                paymentRepository.save(existingPayment);

        auditLogService.record(
                "PAYMENT_UPDATED",
                "Payment",
                savedPayment.getId(),
                "order=" + savedPayment.getOrder().getId()
                        + ", amount=" + savedPayment.getAmount()
                        + " " + savedPayment.getCurrency()
                        + ", status=" + savedPayment.getStatus());

        return savedPayment;
    }

    @Override
    public Payment markPaid(Long id) {
        Payment existingPayment = getPaymentById(id);

        existingPayment.setStatus(PaymentStatus.COMPLETED);

        if (existingPayment.getPaidAt() == null) {
            existingPayment.setPaidAt(LocalDateTime.now());
        }

        Payment paidPayment =
                paymentRepository.save(existingPayment);

        auditLogService.record(
                "PAYMENT_MARKED_PAID",
                "Payment",
                paidPayment.getId(),
                "order=" + paidPayment.getOrder().getId()
                        + ", amount=" + paidPayment.getAmount()
                        + " " + paidPayment.getCurrency()
                        + ", status=" + paidPayment.getStatus());

        return paidPayment;
    }

    @Override
    public void deletePayment(Long id) {
        Payment payment = getPaymentById(id);

        String details = "order=" + payment.getOrder().getId()
                + ", amount=" + payment.getAmount()
                + " " + payment.getCurrency()
                + ", status=" + payment.getStatus();

        paymentRepository.delete(payment);

        auditLogService.record(
                "PAYMENT_DELETED",
                "Payment",
                id,
                details);
    }
}
