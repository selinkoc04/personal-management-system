package com.pms.domain;

/**
 * İşten ayrılış nedeni.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum TerminationReason {
    RESIGNATION("İstifa"),
    DISMISSAL("İşveren Tarafından Fesih"),
    RETIREMENT("Emeklilik"),
    CONTRACT_END("Sözleşme Sona Ermesi"),
    MUTUAL_AGREEMENT("Karşılıklı Anlaşma"),
    DEATH("Vefat"),
    OTHER("Diğer");

    private final String label;

    TerminationReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
