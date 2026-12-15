package com.portfolio.airlinebooking.user.service;

import java.util.UUID;
import org.springframework.stereotype.Service;

import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.dto.UserProfileResponse;
import com.portfolio.airlinebooking.user.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import com.portfolio.airlinebooking.common.dto.PageResponse;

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
    @Transactional(readOnly = true) // hanya membaca
    public PageResponse<UserProfileResponse> list(int page, int size) {
        // Urut dari yang terbaru; id sebagai pembeda agar urutan stabil antar halaman
        var result = users.findAll(PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"))));
        return PageResponse.from(result.map(u -> new UserProfileResponse(
                u.getId(), u.getEmail(), u.getFullName(), u.getRole())));
    }
}

