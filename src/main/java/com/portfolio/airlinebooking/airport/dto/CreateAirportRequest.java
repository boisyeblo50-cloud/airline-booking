package com.portfolio.airlinebooking.airport.dto;

import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.common.validation.ValidTimeZone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Input pembuatan bandara. Tanpa field id atau createdAt, jadi client tidak bisa mengisinya.
// Huruf kecil diterima untuk kode; service mengubahnya menjadi kapital.
public record CreateAirportRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z]{3}$", message = "harus 3 huruf") String iataCode,
        @Pattern(regexp = "^[A-Za-z]{4}$", message = "harus 4 huruf") String icaoCode, // opsional
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "harus kode negara 2 huruf, contoh ID") String countryCode,
        @NotBlank @Size(max = 64) @ValidTimeZone String timeZone,
        AirportStatus status) { // kosong berarti ACTIVE
}