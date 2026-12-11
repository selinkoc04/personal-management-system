package com.pms.exception;

/** İstenen kayıt bulunamadığında fırlatılır (HTTP 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String entityName, Long id) {
        return new NotFoundException(entityName + " bulunamadı (id: " + id + ")");
    }
}
