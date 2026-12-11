package com.pms.domain;

/**
 * Sistem kullanıcı rolleri.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum Role {
    ADMIN("Sistem Yöneticisi"),
    HR("İnsan Kaynakları"),
    EMPLOYEE("Personel");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
