package com.portfolio.airlinebooking.common.security;

import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

// Aturan bersama untuk semua katalog (bandara, maskapai, pesawat): siapa yang boleh
// melihat data berstatus INACTIVE. Peran lain hanya melihat data ACTIVE.
public final class CatalogVisibility {

    private static final Set<String> MANAGER_AUTHORITIES =
            Set.of("ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_FLIGHT_MANAGER");

    private CatalogVisibility() { }

    public static boolean canSeeInactive(Authentication authentication) {
        if (authentication == null) {
            return false; // tidak ada identitas: gunakan pandangan paling terbatas
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(MANAGER_AUTHORITIES::contains); // pencocokan persis, bukan awalan
    }
}