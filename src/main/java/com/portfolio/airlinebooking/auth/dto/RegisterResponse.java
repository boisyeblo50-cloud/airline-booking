package com.portfolio.airlinebooking.auth.dto;

import java.util.UUID;
import com.portfolio.airlinebooking.user.entity.Role;

// DTO output: password dan hash tidak pernah dikirim
public record RegisterResponse(UUID id, String email, String fullName, Role role) { }