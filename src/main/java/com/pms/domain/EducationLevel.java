package com.pms.domain;

/**
 * Öğrenim durumu.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum EducationLevel {
    PRIMARY("İlkokul"),
    SECONDARY("Ortaokul"),
    HIGH_SCHOOL("Lise"),
    ASSOCIATE("Ön Lisans"),
    BACHELOR("Lisans"),
    MASTER("Yüksek Lisans"),
    DOCTORATE("Doktora");

    private final String label;

    EducationLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
