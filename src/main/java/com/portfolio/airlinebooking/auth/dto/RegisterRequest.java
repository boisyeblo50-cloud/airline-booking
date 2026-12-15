package com.portfolio.airlinebooking.auth.dto;

import jakarta.validation.constraints.*;

// DTO input. Sengaja tanpa field "role" agar client tidak bisa menjadi admin
public record RegisterRequest(
        @NotBlank @Email @Size(max = 254) String email,
        // BCrypt maksimal 72 byte, jadi dibatasi karakter ASCII
        @NotBlank @Size(min = 8, max = 72) @Pattern(regexp = "^[\\x20-\\x7E]*$") String password,
        @NotBlank @Size(max = 100) String fullName) {

    @Override // Cegah password tercetak di log
    public String toString() {
        return "RegisterRequest[protected]";
    }
}