package com.portfolio.airlinebooking.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController                 // Menerima HTTP, mengembalikan JSON
@RequestMapping("/api/v1/auth") // Versi API ada di URL
public class AuthController {

    private final RegistrationService service;

    public AuthController(RegistrationService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED) // 201
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request); // @Valid menjalankan validasi DTO
    }
}