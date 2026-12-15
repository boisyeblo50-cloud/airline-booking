package com.portfolio.airlinebooking.auth.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.portfolio.airlinebooking.auth.entity.RefreshToken;
import com.portfolio.airlinebooking.auth.repository.RefreshTokenRepository;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.repository.UserRepository;

// Menguji RefreshTokenService tanpa database (dependency ditiru dengan Mockito)
class RefreshTokenServiceTest {

    private final RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
    private final RefreshTokenService service = new RefreshTokenService(
            repository, mock(UserRepository.class), mock(TokenService.class));

    // Membuat token aktif milik satu sesi (family)
    private RefreshToken activeToken(UUID family) {
        return new RefreshToken(UUID.randomUUID(), family, "hash",
                Instant.now().plusSeconds(60));
    }

    @Test // Mock mengembalikan Optional kosong
    void unknownTokenIsRejected() {
        assertThrows(UnauthorizedException.class, () -> service.rotate("tidak-ada"));
    }

    @Test // Token yang sudah dicabut dipakai lagi: seluruh sesi dicabut
    void reusedTokenRevokesFamily() {
        UUID family = UUID.randomUUID();
        RefreshToken token = activeToken(family);
        token.revoke(Instant.now());
        when(repository.findByTokenHash(anyString())).thenReturn(Optional.of(token));

        assertThrows(UnauthorizedException.class, () -> service.rotate("lama"));

        verify(repository).revokeFamily(eq(family), any());
    }

    @Test // Logout mencabut seluruh sesi
    void logoutRevokesWholeFamily() {
        UUID family = UUID.randomUUID();
        when(repository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(activeToken(family)));

        service.logout("token-aktif");

        verify(repository).revokeFamily(eq(family), any());
    }

    @Test // Token tidak dikenal: tidak ada yang dicabut dan tidak ada error
    void logoutWithUnknownTokenDoesNothing() {
        service.logout("tidak-ada");

        verify(repository, never()).revokeFamily(any(), any());
    }
}