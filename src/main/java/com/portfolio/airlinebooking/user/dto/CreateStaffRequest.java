package com.portfolio.airlinebooking.user.dto;

import com.portfolio.airlinebooking.user.entity.Role;
import jakarta.validation.constraints.*;

// Input pembuatan akun staf. Role wajib diisi dan diperiksa lagi di service.
public record CreateStaffRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 12, max = 72) @Pattern(regexp = "^[\\x20-\\x7E]*$") String password,
        @NotBlank @Size(max = 100) String fullName,
        @NotNull Role role) {

    @Override // Password tidak boleh masuk log
    public String toString() { return "CreateStaffRequest[protected]"; }
}