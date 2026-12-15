package com.portfolio.airlinebooking.auth.controller;

import com.portfolio.airlinebooking.auth.dto.LoginRequest;
import com.portfolio.airlinebooking.auth.dto.LoginResponse; // <-- Tambahkan baris ini
import com.portfolio.airlinebooking.auth.dto.RegisterRequest;
import com.portfolio.airlinebooking.auth.dto.RegisterResponse;
import com.portfolio.airlinebooking.auth.service.LoginService;
import com.portfolio.airlinebooking.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registration;
    private final LoginService loginService;

    public AuthController(RegistrationService registration, LoginService loginService) {
        this.registration = registration;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED) // 201
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return registration.register(request);
    }

    @PostMapping("/login") // 200
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }
}
