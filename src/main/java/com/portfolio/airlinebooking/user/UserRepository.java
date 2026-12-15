package com.portfolio.airlinebooking.user;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

// Akses database; implementasinya dibuat otomatis oleh Spring Data
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email); // Query dibentuk dari nama method
}