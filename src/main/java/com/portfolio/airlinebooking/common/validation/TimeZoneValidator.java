package com.portfolio.airlinebooking.common.validation;

import java.time.ZoneId;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TimeZoneValidator implements ConstraintValidator<ValidTimeZone, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // null dibiarkan lolos; kewajiban mengisi ditangani @NotBlank.
        // Pencocokan huruf besar-kecil ketat: "asia/jayapura" ditolak.
        return value == null || ZoneId.getAvailableZoneIds().contains(value);
    }
}