package com.portfolio.airlinebooking.user.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.portfolio.airlinebooking.common.dto.PageResponse;
import com.portfolio.airlinebooking.user.dto.UserProfileResponse;
import com.portfolio.airlinebooking.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import com.portfolio.airlinebooking.user.dto.CreateStaffRequest;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    private static final int MAX_SIZE = 100;
    private final UserService service;

    public AdminUserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')") // role lain mendapat 403
    public PageResponse<UserProfileResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Ukuran halaman dibatasi agar satu request tidak bisa menarik seluruh tabel
        return service.list(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_SIZE));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201
    @PreAuthorize("hasRole('SUPER_ADMIN')") // ADMIN pun mendapat 403
    public UserProfileResponse create(@Valid @RequestBody CreateStaffRequest request) {
        return service.createStaff(request);
    }
}