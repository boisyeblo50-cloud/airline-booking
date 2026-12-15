package com.portfolio.airlinebooking.user.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity                  // Class ini dipetakan ke tabel
@Table(name = "users")   // "user" adalah kata khusus PostgreSQL
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // ID sulit ditebak
    private UUID id;

    @Column(nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING) // Simpan nama role, bukan angka urutan
    @Column(nullable = false)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;   // Waktu UTC, cocok dengan TIMESTAMPTZ

    protected User() { }         // Dibutuhkan JPA

    public User(String email, String passwordHash, String fullName, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
}