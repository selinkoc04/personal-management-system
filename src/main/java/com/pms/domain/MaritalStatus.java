package com.pms.domain;

/**
 * Medeni durum.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum MaritalStatus {
    SINGLE("Bekar"),
    MARRIED("Evli"),
    DIVORCED("Boşanmış"),
    WIDOWED("Dul");

    private final String label;

    MaritalStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
