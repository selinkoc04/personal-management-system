package com.pms.domain;

/**
 * İzin türleri. Her tür için ayrı bir LeavePolicy (strateji) bean'\''i bulunur.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum LeaveType {
    ANNUAL("Yıllık İzin"),
    SICK("Hastalık İzni (Rapor)"),
    EXCUSE("Mazeret İzni"),
    MARRIAGE("Evlilik İzni"),
    PATERNITY("Babalık İzni"),
    BEREAVEMENT("Vefat İzni"),
    MATERNITY("Doğum İzni"),
    UNPAID("Ücretsiz İzin");

    private final String label;

    LeaveType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
