package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Payment;
import com.mooc.onlinemooc.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Payment records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByOrderId(Long orderId);

    List<Payment> findByStatus(PaymentStatus status);

    boolean existsByOrderIdAndStatus(
            Long orderId,
            PaymentStatus status);
}
