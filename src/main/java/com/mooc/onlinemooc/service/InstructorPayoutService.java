package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.InstructorPayout;

import java.util.List;

public interface InstructorPayoutService {

    InstructorPayout getPayoutById(Long id);

    List<InstructorPayout> getAllPayouts();

    List<InstructorPayout> getPayoutsByInstructor(Long instructorId);

    List<InstructorPayout> getPayoutsByStatus(String status);

    InstructorPayout createPayout(InstructorPayout payout);

    InstructorPayout updatePayout(
            Long id,
            InstructorPayout updatedPayout);

    InstructorPayout markPaid(Long id);

    void deletePayout(Long id);
}
