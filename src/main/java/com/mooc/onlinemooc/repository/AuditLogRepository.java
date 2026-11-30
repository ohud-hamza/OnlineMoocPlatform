package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing AuditLog records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            String entityType,
            Long entityId);

    List<AuditLog> findByActionOrderByCreatedAtDesc(String action);
}
