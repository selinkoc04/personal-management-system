package com.pms.event;

import com.pms.domain.AuditAction;

/**
 * Bir kayıt oluşturulduğunda/değiştirildiğinde servisler tarafından yayınlanır.
 * Servisler denetim kaydının nasıl tutulduğunu bilmez; sadece olayı yayınlar.
 * Olayı {@link AuditEventListener} dinler (gevşek bağlılık / loose coupling).
 */
public record EntityChangedEvent(String entityType, Long entityId, AuditAction action, String description) {
}
