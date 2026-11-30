package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Refund;

import java.util.List;

public interface RefundService {

    Refund getRefundById(Long id);

    List<Refund> getAllRefunds();

    List<Refund> getRefundsByPayment(Long paymentId);

    List<Refund> getRefundsByStatus(String status);

    Refund createRefund(Refund refund);

    Refund updateRefund(
            Long id,
            Refund updatedRefund);

    Refund processRefund(
            Long id,
            Refund processedRefund);

    void deleteRefund(Long id);
}
