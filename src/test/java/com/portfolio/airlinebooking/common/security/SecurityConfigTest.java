package com.portfolio.airlinebooking.common.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

// Memastikan claim "role" di token menjadi authority yang benar
class SecurityConfigTest {

    private boolean hasAuthority(String role, String expected) {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256")
                .subject("user-1").claim("role", role).build();
        return SecurityConfig.jwtAuthenticationConverter().convert(jwt)
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(expected));
    }

    @Test
    void roleClaimBecomesRoleAuthority() {
        assertTrue(hasAuthority("ADMIN", "ROLE_ADMIN"));
    }

    @Test
    void customerDoesNotGetAdminAuthority() {
        assertFalse(hasAuthority("CUSTOMER", "ROLE_ADMIN"));
    }
}