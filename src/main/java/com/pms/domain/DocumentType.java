package com.pms.domain;

/**
 * Personel özlük dosyasındaki belge türleri.
 * Her değerin arayüzde gösterilecek Türkçe karşılığı {@code label} alanında tutulur.
 */
public enum DocumentType {
    CONTRACT("İş Sözleşmesi"),
    IDENTITY("Kimlik Fotokopisi"),
    DIPLOMA("Diploma"),
    HEALTH_REPORT("Sağlık Raporu"),
    CRIMINAL_RECORD("Adli Sicil Kaydı"),
    CERTIFICATE("Sertifika"),
    OTHER("Diğer");

    private final String label;

    DocumentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
