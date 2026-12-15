package com.portfolio.airlinebooking.auth.service;

import java.util.Locale;

import com.portfolio.airlinebooking.auth.dto.RegisterRequest;
import com.portfolio.airlinebooking.auth.dto.RegisterResponse;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.airlinebooking.common.exception.ConflictException;

@Service // Tempat business logic
public class RegistrationService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public RegistrationService(UserRepository users, PasswordEncoder encoder) { // constructor injection
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional // Gagal di tengah jalan = semua dibatalkan
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT); // A@x.com = a@x.com
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email sudah terdaftar");
        }
        try {
            User user = users.saveAndFlush(new User(email,
                    encoder.encode(request.password()),
                    request.fullName().trim(),
                    Role.CUSTOMER)); // Role ditentukan server
            return new RegisterResponse(user.getId(), user.getEmail(),
                    user.getFullName(), user.getRole());
        } catch (DataIntegrityViolationException ex) {
            // Dua request bersamaan bisa lolos cek di atas; UNIQUE constraint menahannya
            throw new ConflictException("Email sudah terdaftar");
        }
    }
}