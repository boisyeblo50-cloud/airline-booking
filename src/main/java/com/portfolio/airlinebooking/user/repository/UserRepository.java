package com.portfolio.airlinebooking.user.repository;

import com.portfolio.airlinebooking.auth.dto.LoginRequest;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;
import com.portfolio.airlinebooking.user.entity.Role;
import java.util.UUID;

import com.portfolio.airlinebooking.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

// Akses database; implementasinya dibuat otomatis oleh Spring Data
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email); // Query dibentuk dari nama method
    java.util.Optional<User> findByEmail(String email); // Dipakai LoginService
    boolean existsByRole(Role role); // Dipakai SuperAdminInitializer
}