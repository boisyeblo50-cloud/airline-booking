package com.portfolio.airlinebooking.user.dto;

import java.util.UUID;
import com.portfolio.airlinebooking.user.entity.Role;

// Data profil yang aman dikirim, tanpa password hash
public record UserProfileResponse(UUID id, String email, String fullName, Role role) { }