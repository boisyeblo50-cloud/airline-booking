package com.portfolio.airlinebooking.airport.dto;

import com.portfolio.airlinebooking.common.validation.ValidTimeZone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Input perubahan bandara. Tidak ada iataCode dan status: keduanya tidak diubah lewat PUT.
// Field tambahan yang dikirim client (misalnya iataCode) diabaikan.
public record UpdateAirportRequest(
        @Pattern(regexp = "^[A-Za-z]{4}$", message = "harus 4 huruf") String icaoCode, // kosong = dihapus
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "harus kode negara 2 huruf, contoh ID") String countryCode,
        @NotBlank @Size(max = 64) @ValidTimeZone String timeZone,
        @NotNull Long version) { // versi data yang dilihat client (dari respons GET atau POST)
}