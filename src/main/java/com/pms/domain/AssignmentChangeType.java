package com.pms.domain;

/**
 * Görev/departman geçmişindeki değişikliğin türü.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum AssignmentChangeType {
    HIRE("İşe Giriş"),
    PROMOTION("Terfi"),
    TRANSFER("Departman Transferi"),
    POSITION_CHANGE("Görev Değişikliği"),
    SALARY_CHANGE("Maaş Düzenlemesi");

    private final String label;

    AssignmentChangeType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
