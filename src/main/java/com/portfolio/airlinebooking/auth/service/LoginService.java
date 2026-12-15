package com.portfolio.airlinebooking.auth.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.portfolio.airlinebooking.auth.dto.LoginRequest;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;
import com.portfolio.airlinebooking.auth.dto.LoginResponse;

@Service // Dipanggil AuthController
public class LoginService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final String dummyHash;

    public LoginService(UserRepository users, PasswordEncoder encoder, TokenService tokens) {
        this.users = users;
        this.encoder = encoder;
        this.tokens = tokens;
        this.dummyHash = encoder.encode("dummy-password");
    }

    public LoginResponse login(LoginRequest request) {
        var user = users.findByEmail(request.email().toLowerCase(Locale.ROOT));
        // Email tidak ada tetap dicocokkan agar waktu respons mirip
        boolean matches = encoder.matches(request.password(),
                user.map(User::getPasswordHash).orElse(dummyHash));
        if (user.isEmpty() || !matches) {
            throw new UnauthorizedException("Email atau password salah"); // 401
        }
        return new LoginResponse(tokens.createAccessToken(user.get()),
                "Bearer", tokens.expiresInSeconds());
    }
}