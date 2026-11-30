package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Refund;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.RefundRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.RefundService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;
    private final AuditLogService auditLogService;

    public RefundServiceImpl(
            RefundRepository refundRepository,
            AuditLogService auditLogService) {
        this.refundRepository = refundRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Refund getRefundById(Long id) {
        return refundRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Refund not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Refund> getAllRefunds() {
        return refundRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Refund> getRefundsByPayment(Long paymentId) {
        return refundRepository.findByPaymentId(paymentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Refund> getRefundsByStatus(String status) {
        return refundRepository.findByStatus(status);
    }

    @Override
    public Refund createRefund(Refund refund) {
        Refund savedRefund = refundRepository.save(refund);

        auditLogService.record(
                "REFUND_CREATED",
                "Refund",
                savedRefund.getId(),
                "payment=" + savedRefund.getPayment().getId()
                        + ", amount=" + savedRefund.getAmount()
                        + ", status=" + savedRefund.getStatus());

        return savedRefund;
    }

    @Override
    public Refund updateRefund(
            Long id,
            Refund updatedRefund) {
        Refund existingRefund = getRefundById(id);

        if (updatedRefund.getAmount() != null) {
            existingRefund.setAmount(
                    updatedRefund.getAmount());
        }

        existingRefund.setReason(updatedRefund.getReason());

        if (updatedRefund.getStatus() != null) {
            existingRefund.setStatus(updatedRefund.getStatus());
        }

        return refundRepository.save(existingRefund);
    }

    @Override
    public Refund processRefund(
            Long id,
            Refund processedRefund) {
        Refund existingRefund = getRefundById(id);

        if (processedRefund.getStatus() != null) {
            existingRefund.setStatus(
                    processedRefund.getStatus());
        }

        LocalDateTime processedAt =
                processedRefund.getProcessedAt();

        existingRefund.setProcessedAt(
                processedAt != null ? processedAt
                        : LocalDateTime.now());

        return refundRepository.save(existingRefund);
    }

    @Override
    public void deleteRefund(Long id) {
        Refund refund = getRefundById(id);
        refundRepository.delete(refund);
    }
}
