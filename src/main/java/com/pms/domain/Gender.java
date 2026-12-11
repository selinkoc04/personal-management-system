package com.pms.domain;

/**
 * Personelin cinsiyeti.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum Gender {
    MALE("Erkek"),
    FEMALE("Kadın");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
