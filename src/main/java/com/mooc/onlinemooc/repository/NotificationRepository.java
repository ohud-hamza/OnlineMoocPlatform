package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Notification records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(
            Long userId);
}
