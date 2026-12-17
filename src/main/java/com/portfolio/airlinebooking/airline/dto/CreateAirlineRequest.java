package com.portfolio.airlinebooking.airline.dto;

import com.portfolio.airlinebooking.airline.entity.AirlineStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Input pembuatan maskapai. Tanpa id, createdAt, atau version: client tidak bisa mengisinya.
// Huruf kecil diterima untuk kode; service mengubahnya menjadi kapital.
public record CreateAirlineRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{2}$", message = "harus 2 karakter huruf atau angka") String iataCode,
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "harus 3 huruf") String icaoCode, // opsional
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "harus kode negara 2 huruf, contoh ID") String countryCode,
        AirlineStatus status) { // kosong berarti ACTIVE
}