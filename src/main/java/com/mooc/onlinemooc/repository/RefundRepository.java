package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Refund records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByPaymentId(Long paymentId);

    List<Refund> findByStatus(String status);
}
