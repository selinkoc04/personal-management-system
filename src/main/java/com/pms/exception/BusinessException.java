package com.pms.exception;

/** İş kuralı ihlallerinde fırlatılır (ör. yetersiz izin bakiyesi). Mesaj kullanıcıya gösterilir. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
