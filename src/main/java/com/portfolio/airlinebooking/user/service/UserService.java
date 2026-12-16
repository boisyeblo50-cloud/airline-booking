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
//Import baru
import org.springframework.security.crypto.password.PasswordEncoder;
import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.user.dto.CreateStaffRequest;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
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

    private static final java.util.Set<Role> STAFF_ROLES = java.util.EnumSet.of(
            Role.ADMIN, Role.FLIGHT_MANAGER, Role.BOOKING_STAFF, Role.FINANCE_ADMIN);

 //File baru admin creare staf

    @Transactional
    public UserProfileResponse createStaff(CreateStaffRequest request) {
        if (!STAFF_ROLES.contains(request.role())) {
            throw new IllegalArgumentException("Role tidak diizinkan untuk akun staf");
        }
        String email = request.email().toLowerCase(java.util.Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email sudah terdaftar");
        }
        try {
            User saved = users.saveAndFlush(new User(email,
                    encoder.encode(request.password()), request.fullName().trim(), request.role()));
            return new UserProfileResponse(saved.getId(), saved.getEmail(),
                    saved.getFullName(), saved.getRole());
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ConflictException("Email sudah terdaftar"); // dua request bersamaan
        }
    }
}

