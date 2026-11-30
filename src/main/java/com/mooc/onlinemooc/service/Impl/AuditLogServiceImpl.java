package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.AuditLog;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.AuditLogRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuditLogServiceImpl implements AuditLogService {

    private static final Logger log =
            LoggerFactory.getLogger(AuditLogServiceImpl.class);

    private final AuditLogRepository auditLogRepository;

    private final UserRepository userRepository;

    public AuditLogServiceImpl(
            AuditLogRepository auditLogRepository,
            UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLog getLogById(Long id) {
        return auditLogRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "AuditLog not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByUser(Long userId) {
        return auditLogRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByEntity(
            String entityType,
            Long entityId) {
        return auditLogRepository
                .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                        entityType, entityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByAction(String action) {
        return auditLogRepository
                .findByActionOrderByCreatedAtDesc(action);
    }

    @Override
    public void record(
            String action,
            String entityType,
            Long entityId,
            String details) {
        AuditLog auditLog = new AuditLog();

        auditLog.setUser(currentActor());
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDetails(details);

        auditLogRepository.save(auditLog);
    }

    // The acting account comes from the security context, so no caller has to
    // pass it; a call without a principal writes the row with a null actor
    private User currentActor() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    log.warn("No user matches the authenticated "
                            + "principal {}, recording the audit entry "
                            + "without an actor", email);
                    return null;
                });
    }

    @Override
    public AuditLog createLog(AuditLog log) {
        return auditLogRepository.save(log);
    }
}
