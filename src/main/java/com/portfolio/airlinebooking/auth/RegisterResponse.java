package com.portfolio.airlinebooking.auth;

import java.util.UUID;
import com.portfolio.airlinebooking.user.Role;

// DTO output: password dan hash tidak pernah dikirim
public record RegisterResponse(UUID id, String email, String fullName, Role role) { }