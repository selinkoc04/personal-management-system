package com.pms.event;

import com.pms.service.AuditLogService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * {@link EntityChangedEvent} olaylarını dinleyip denetim kaydı oluşturur.
 * {@code @EventListener} senkron çalışır; yani denetim kaydı, olayı yayınlayan
 * servisin transaction'ı içinde yazılır. İşlem geri alınırsa denetim kaydı da geri alınır.
 */
@Component
public class AuditEventListener {

    private final AuditLogService auditLogService;

    public AuditEventListener(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @EventListener
    public void onEntityChanged(EntityChangedEvent event) {
        auditLogService.record(event.entityType(), event.entityId(), event.action(), event.description());
    }
}
