package com.portfolio.airlinebooking.user.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.portfolio.airlinebooking.support.AbstractIntegrationTest;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;

// Menguji aturan yang dijaga DATABASE, bukan hanya kode Java.
class UserRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository users;

    // Email unik per test, karena database dipakai bersama
    private static String uniqueEmail() {
        return "it-" + UUID.randomUUID() + "@example.com";
    }

    @Test
    void savesAndFindsByEmail() {
        String email = uniqueEmail();
        users.saveAndFlush(new User(email, "hash", "Tester", Role.CUSTOMER));

        var found = users.findByEmail(email);

        assertTrue(found.isPresent());
        assertNotNull(found.get().getId());
        assertEquals(Role.CUSTOMER, found.get().getRole());
    }

    @Test // Dijaga UNIQUE constraint uk_users_email
    void databaseRejectsDuplicateEmail() {
        String email = uniqueEmail();
        users.saveAndFlush(new User(email, "hash", "A", Role.CUSTOMER));

        assertThrows(DataIntegrityViolationException.class,
                () -> users.saveAndFlush(new User(email, "hash", "B", Role.CUSTOMER)));
    }

    @Test // Dijaga CHECK constraint ck_users_email_lower
    void databaseRejectsUppercaseEmail() {
        assertThrows(DataIntegrityViolationException.class,
                () -> users.saveAndFlush(new User(
                        "UPPER-" + UUID.randomUUID() + "@Example.com", "hash", "C", Role.CUSTOMER)));
    }
}