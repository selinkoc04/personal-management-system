package com.pms.domain;

/**
 * Personelin çalışma durumu.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum EmploymentStatus {
    ACTIVE("Aktif"),
    TERMINATED("Ayrıldı");

    private final String label;

    EmploymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
