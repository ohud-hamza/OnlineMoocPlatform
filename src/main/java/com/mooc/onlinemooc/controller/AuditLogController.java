package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.AuditLog;
import com.mooc.onlinemooc.service.AuditLogService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // Get all audit logs
    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllLogs() {
        return ResponseEntity.ok(
                auditLogService.getAllLogs());
    }

    // Get audit log by ID
    @GetMapping("/{id}")
    public ResponseEntity<AuditLog> getLogById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                auditLogService.getLogById(id));
    }

    // Get all audit logs of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AuditLog>> getLogsByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                auditLogService.getLogsByUser(userId));
    }

    // Get all audit logs of a specific entity
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<AuditLog>> getLogsByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(
                auditLogService.getLogsByEntity(
                        entityType, entityId));
    }

    // Get all audit logs of a specific action
    @GetMapping("/action/{action}")
    public ResponseEntity<List<AuditLog>> getLogsByAction(
            @PathVariable String action) {
        return ResponseEntity.ok(
                auditLogService.getLogsByAction(action));
    }

    // Create an audit log entry
    @PostMapping
    public ResponseEntity<AuditLog> createLog(
            @RequestBody AuditLog log) {
        AuditLog createdLog = auditLogService.createLog(log);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdLog);
    }
}
