package com.portfolio.airlinebooking.auth.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 72) @Pattern(regexp = "^[\\x20-\\x7E]*$") String password) {

    @Override // Password tidak boleh masuk log
    public String toString() { return "LoginRequest[protected]"; }
}