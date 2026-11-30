package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.AuditLog;

import java.util.List;

public interface AuditLogService {

    AuditLog getLogById(Long id);

    List<AuditLog> getAllLogs();

    List<AuditLog> getLogsByUser(Long userId);

    List<AuditLog> getLogsByEntity(
            String entityType,
            Long entityId);

    List<AuditLog> getLogsByAction(String action);

    // The acting account is taken from the security context inside the
    // implementation, so callers only describe the transition
    void record(
            String action,
            String entityType,
            Long entityId,
            String details);

    AuditLog createLog(AuditLog log);
}
