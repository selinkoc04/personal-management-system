package com.pms.domain;

/**
 * İzin kaydının durumu.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum LeaveStatus {
    ACTIVE("Geçerli"),
    CANCELLED("İptal Edildi");

    private final String label;

    LeaveStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
