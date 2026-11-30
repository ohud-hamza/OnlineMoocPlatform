package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Payment;
import com.mooc.onlinemooc.entity.PaymentStatus;

import java.util.List;

public interface PaymentService {

    Payment getPaymentById(Long id);

    List<Payment> getAllPayments();

    List<Payment> getPaymentsByOrder(Long orderId);

    List<Payment> getPaymentsByStatus(PaymentStatus status);

    Payment createPayment(Payment payment);

    Payment updatePayment(
            Long id,
            Payment updatedPayment);

    Payment markPaid(Long id);

    void deletePayment(Long id);
}
