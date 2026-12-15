package com.portfolio.airlinebooking.user.service;

import java.util.UUID;
import org.springframework.stereotype.Service;

import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.dto.UserProfileResponse;
import com.portfolio.airlinebooking.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public UserProfileResponse getProfile(UUID id) {
        // Token sah tetapi usernya sudah tidak ada: tolak dengan 401
        var user = users.findById(id)
                .orElseThrow(() -> new UnauthorizedException("Akun tidak ditemukan"));
        return new UserProfileResponse(user.getId(), user.getEmail(),
                user.getFullName(), user.getRole());
    }
}