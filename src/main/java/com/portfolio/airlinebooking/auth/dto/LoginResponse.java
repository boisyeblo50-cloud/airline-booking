package com.portfolio.airlinebooking.auth.dto;

// Response login: dipakai LoginService dan AuthController
public record LoginResponse(String accessToken, String tokenType, long expiresIn) { }
