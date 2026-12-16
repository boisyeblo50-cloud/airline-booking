package com.portfolio.airlinebooking.common.validation;

import java.lang.annotation.*;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

// Anotasi validasi buatan sendiri: dipasang pada field berisi nama zona waktu.
// Logikanya ada di TimeZoneValidator.
@Documented
@Constraint(validatedBy = TimeZoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTimeZone {
    String message() default "bukan nama zona waktu IANA yang valid (contoh: Asia/Jayapura)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}