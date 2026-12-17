package com.portfolio.airlinebooking.common.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;

class CatalogVisibilityTest {

    private Authentication as(String authority) {
        return new UsernamePasswordAuthenticationToken("user", "n/a",
                AuthorityUtils.createAuthorityList(authority));
    }

    @Test
    void managerRolesSeeInactive() {
        assertTrue(CatalogVisibility.canSeeInactive(as("ROLE_SUPER_ADMIN")));
        assertTrue(CatalogVisibility.canSeeInactive(as("ROLE_ADMIN")));
        assertTrue(CatalogVisibility.canSeeInactive(as("ROLE_FLIGHT_MANAGER")));
    }

    @Test
    void otherRolesDoNotSeeInactive() {
        assertFalse(CatalogVisibility.canSeeInactive(as("ROLE_CUSTOMER")));
        assertFalse(CatalogVisibility.canSeeInactive(as("ROLE_BOOKING_STAFF")));
        assertFalse(CatalogVisibility.canSeeInactive(as("ROLE_FINANCE_ADMIN")));
    }

    @Test
    void noAuthenticationDoesNotSeeInactive() {
        assertFalse(CatalogVisibility.canSeeInactive(null));
    }

    @Test // pencocokan persis: nama mirip tidak cukup
    void similarAuthorityNameDoesNotCount() {
        assertFalse(CatalogVisibility.canSeeInactive(as("ROLE_ADMINISTRATOR")));
    }
}