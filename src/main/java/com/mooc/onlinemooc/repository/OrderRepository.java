package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Order records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStudentId(Long studentId);

    List<Order> findByStatus(OrderStatus status);
}
