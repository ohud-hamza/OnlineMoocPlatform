package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing OrderItem records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByCourseId(Long courseId);

    boolean existsByOrderIdAndCourseId(
            Long orderId,
            Long courseId);
}
