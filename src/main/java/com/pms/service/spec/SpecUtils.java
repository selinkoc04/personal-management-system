package com.pms.service.spec;

import java.util.Locale;

/** Specification sınıflarında ortak yardımcı metotlar. */
final class SpecUtils {

    private static final Locale TR = Locale.forLanguageTag("tr");

    private SpecUtils() {
    }

    static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /** SQL LIKE için "%anahtar%" kalıbı üretir (küçük harfe çevirerek). */
    static String likePattern(String keyword) {
        return "%" + keyword.trim().toLowerCase(TR) + "%";
    }
}
