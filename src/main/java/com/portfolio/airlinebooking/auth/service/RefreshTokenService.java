package com.portfolio.airlinebooking.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.airlinebooking.auth.dto.LoginResponse;
import com.portfolio.airlinebooking.auth.entity.RefreshToken;
import com.portfolio.airlinebooking.auth.repository.RefreshTokenRepository;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.repository.UserRepository;

@Service
public class RefreshTokenService {

    private static final Duration TTL = Duration.ofDays(7);
    private static final String INVALID = "Refresh token tidak valid";

    private final SecureRandom random = new SecureRandom();
    private final RefreshTokenRepository repository;
    private final UserRepository users;
    private final TokenService tokens;

    public RefreshTokenService(RefreshTokenRepository repository,
                               UserRepository users, TokenService tokens) {
        this.repository = repository;
        this.users = users;
        this.tokens = tokens;
    }

    @Transactional
    public String issue(UUID userId) { // Dipanggil saat login: sesi baru
        return create(userId, UUID.randomUUID());
    }

    // noRollbackFor: pencabutan saat reuse tetap tersimpan walau melempar 401
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public LoginResponse rotate(String rawToken) {
        var current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new UnauthorizedException(INVALID));
        Instant now = Instant.now();

        if (current.isRevoked()) { // Token lama dipakai lagi
            repository.revokeFamily(current.getFamilyId(), now);
            throw new UnauthorizedException(INVALID);
        }
        if (current.isExpired(now)) {
            throw new UnauthorizedException(INVALID);
        }
        var user = users.findById(current.getUserId())
                .orElseThrow(() -> new UnauthorizedException(INVALID));

        current.revoke(now); // Sekali pakai
        String next = create(user.getId(), current.getFamilyId());
        return new LoginResponse(tokens.createAccessToken(user), next,
                "Bearer", tokens.expiresInSeconds());
    }

    @Transactional // Wajib: query update butuh transaksi
    public void logout(String rawToken) {
        // Token tidak dikenal diabaikan, tanpa error, agar tidak membocorkan informasi
        repository.findByTokenHash(hash(rawToken))
                .ifPresent(token -> repository.revokeFamily(token.getFamilyId(), Instant.now()));
    }

    private String create(UUID userId, UUID familyId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshToken(userId, familyId, hash(raw), Instant.now().plus(TTL)));
        return raw; // Hanya client yang memegang token asli
    }

    private String hash(String raw) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}