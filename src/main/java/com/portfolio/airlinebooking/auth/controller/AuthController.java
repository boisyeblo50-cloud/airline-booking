package com.portfolio.airlinebooking.auth.controller;

import com.portfolio.airlinebooking.auth.dto.LoginRequest;
import com.portfolio.airlinebooking.auth.dto.LoginResponse;
import com.portfolio.airlinebooking.auth.dto.RefreshRequest;       // BARU
import com.portfolio.airlinebooking.auth.dto.RegisterRequest;
import com.portfolio.airlinebooking.auth.dto.RegisterResponse;
import com.portfolio.airlinebooking.auth.service.LoginService;
import com.portfolio.airlinebooking.auth.service.RefreshTokenService; // BARU
import com.portfolio.airlinebooking.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registration;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokens;

    public AuthController(RegistrationService registration, LoginService loginService,
                          RefreshTokenService refreshTokens) {
        this.registration = registration;
        this.loginService = loginService;
        this.refreshTokens = refreshTokens;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return registration.register(request);

    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }

    @PostMapping("/refresh") // Tukar refresh token dengan token baru
    public LoginResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return refreshTokens.rotate(request.refreshToken());
    }
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204, tanpa body
    public void logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokens.logout(request.refreshToken());
    }
}