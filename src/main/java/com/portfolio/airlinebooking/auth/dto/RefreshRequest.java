package com.portfolio.airlinebooking.auth.dto;

import jakarta.validation.constraints.*;

public record RefreshRequest(@NotBlank @Size(max = 100) String refreshToken) {
    @Override // Token tidak boleh masuk log
    public String toString() { return "RefreshRequest[protected]"; }
}