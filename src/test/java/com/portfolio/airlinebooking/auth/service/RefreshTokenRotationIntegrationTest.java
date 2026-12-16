package com.portfolio.airlinebooking.auth.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.support.AbstractIntegrationTest;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

// Menguji rotasi refresh token dan deteksi reuse pada database sungguhan.
class RefreshTokenRotationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private RefreshTokenService refreshTokens;
    @Autowired
    private UserRepository users;

    private User newUser() {
        return users.saveAndFlush(new User("rt-" + UUID.randomUUID() + "@example.com",
                "hash", "Tester", Role.CUSTOMER));
    }

    @Test
    void rotationIssuesANewToken() {
        User user = newUser();
        String first = refreshTokens.issue(user.getId());

        String second = refreshTokens.rotate(first).refreshToken();

        assertNotEquals(first, second);
    }

    @Test // Reuse token lama: seluruh sesi dicabut, termasuk token terbarunya
    void reuseRevokesTheWholeSession() {
        User user = newUser();
        String first = refreshTokens.issue(user.getId());
        String second = refreshTokens.rotate(first).refreshToken();

        assertThrows(UnauthorizedException.class, () -> refreshTokens.rotate(first));
        assertThrows(UnauthorizedException.class, () -> refreshTokens.rotate(second));
    }

    @Test // Reuse di sesi A tidak boleh mematikan sesi B (perangkat lain)
    void reuseRevokesOnlyTheAffectedSession() {
        User user = newUser();
        String sessionA = refreshTokens.issue(user.getId());
        String sessionB = refreshTokens.issue(user.getId());
        refreshTokens.rotate(sessionA);

        assertThrows(UnauthorizedException.class, () -> refreshTokens.rotate(sessionA));
        assertDoesNotThrow(() -> refreshTokens.rotate(sessionB));
    }
}