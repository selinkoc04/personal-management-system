package com.pms.domain;

/**
 * Denetim kaydındaki işlem türü.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum AuditAction {
    CREATE("Oluşturma"),
    UPDATE("Güncelleme"),
    DELETE("Silme"),
    STATUS_CHANGE("Durum Değişikliği"),
    UPLOAD("Belge Yükleme");

    private final String label;

    AuditAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
