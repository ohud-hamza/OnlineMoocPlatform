package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.InstructorPayout;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.InstructorPayoutRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.InstructorPayoutService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InstructorPayoutServiceImpl
        implements InstructorPayoutService {

    private final InstructorPayoutRepository instructorPayoutRepository;
    private final AuditLogService auditLogService;

    public InstructorPayoutServiceImpl(
            InstructorPayoutRepository instructorPayoutRepository,
            AuditLogService auditLogService) {
        this.instructorPayoutRepository = instructorPayoutRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorPayout getPayoutById(Long id) {
        return instructorPayoutRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "InstructorPayout not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorPayout> getAllPayouts() {
        return instructorPayoutRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorPayout> getPayoutsByInstructor(
            Long instructorId) {
        return instructorPayoutRepository
                .findByInstructorIdOrderByCreatedAtDesc(instructorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorPayout> getPayoutsByStatus(String status) {
        return instructorPayoutRepository
                .findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    public InstructorPayout createPayout(InstructorPayout payout) {
        InstructorPayout savedPayout =
                instructorPayoutRepository.save(payout);

        auditLogService.record(
                "PAYOUT_CREATED",
                "InstructorPayout",
                savedPayout.getId(),
                "instructor="
                        + savedPayout.getInstructor().getId()
                        + ", amount=" + savedPayout.getAmount()
                        + " " + savedPayout.getCurrency()
                        + ", status=" + savedPayout.getStatus());

        return savedPayout;
    }

    @Override
    public InstructorPayout updatePayout(
            Long id,
            InstructorPayout updatedPayout) {
        InstructorPayout existingPayout = getPayoutById(id);

        if (updatedPayout.getAmount() != null) {
            existingPayout.setAmount(updatedPayout.getAmount());
        }

        if (updatedPayout.getCurrency() != null) {
            existingPayout.setCurrency(updatedPayout.getCurrency());
        }

        if (updatedPayout.getStatus() != null) {
            existingPayout.setStatus(updatedPayout.getStatus());
        }

        existingPayout.setProviderReference(
                updatedPayout.getProviderReference());

        if (updatedPayout.getPaidAt() != null) {
            existingPayout.setPaidAt(updatedPayout.getPaidAt());
        }

        return instructorPayoutRepository.save(existingPayout);
    }

    @Override
    public InstructorPayout markPaid(Long id) {
        InstructorPayout existingPayout = getPayoutById(id);

        existingPayout.setStatus("PAID");

        if (existingPayout.getPaidAt() == null) {
            existingPayout.setPaidAt(LocalDateTime.now());
        }

        return instructorPayoutRepository.save(existingPayout);
    }

    @Override
    public void deletePayout(Long id) {
        InstructorPayout payout = getPayoutById(id);
        instructorPayoutRepository.delete(payout);
    }
}
