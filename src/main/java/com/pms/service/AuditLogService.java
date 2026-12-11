package com.pms.service;

import com.pms.domain.AuditAction;
import com.pms.domain.AuditLog;
import com.pms.dto.AuditLogSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AuditLogService {

    void record(String entityType, Long entityId, AuditAction action, String description);

    Page<AuditLog> search(AuditLogSearchCriteria criteria, Pageable pageable);

    List<AuditLog> findRecent();

    List<AuditLog> findForEntity(String entityType, Long entityId);
}
