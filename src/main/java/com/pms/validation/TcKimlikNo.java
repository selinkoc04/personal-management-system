package com.pms.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * T.C. Kimlik Numarası doğrulama anotasyonu. Kontrolü {@link TcKimlikNoValidator} yapar.
 */
@Documented
@Constraint(validatedBy = TcKimlikNoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TcKimlikNo {

    String message() default "Geçerli bir T.C. Kimlik Numarası giriniz";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
