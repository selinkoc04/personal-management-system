package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.AuditLog;
import com.pms.dto.AuditLogSearchCriteria;
import com.pms.repository.AuditLogRepository;
import com.pms.service.AuditLogService;
import com.pms.service.CurrentUserProvider;
import com.pms.service.spec.AuditLogSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    // Tek constructor olduğu için @Autowired yazmaya gerek yoktur; Spring otomatik kullanır.
    public AuditLogServiceImpl(AuditLogRepository auditLogRepository,
                               CurrentUserProvider currentUserProvider,
                               Clock clock) {
        this.auditLogRepository = auditLogRepository;
        this.currentUserProvider = currentUserProvider;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(String entityType, Long entityId, AuditAction action, String description) {
        auditLogRepository.save(new AuditLog(entityType, entityId, action, description,
                currentUserProvider.currentUsernameOrSystem(), LocalDateTime.now(clock)));
    }

    @Override
    public Page<AuditLog> search(AuditLogSearchCriteria criteria, Pageable pageable) {
        return auditLogRepository.findAll(AuditLogSpecifications.matching(criteria), pageable);
    }

    @Override
    public List<AuditLog> findRecent() {
        return auditLogRepository.findTop8ByOrderByCreatedAtDesc();
    }

    @Override
    public List<AuditLog> findForEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId);
    }
}
