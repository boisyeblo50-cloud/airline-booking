package com.portfolio.airlinebooking.user.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.portfolio.airlinebooking.user.config.BootstrapAdminProperties;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

// Menguji SuperAdminInitializer tanpa database (dependency ditiru)
class SuperAdminInitializerTest {

    private static final String GOOD_PASSWORD = "PasswordKuat-2026!";

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    private SuperAdminInitializer initializer(String email, String password) {
        return new SuperAdminInitializer(
                new BootstrapAdminProperties(email, password, "Super Admin"), users, encoder);
    }

    private void run(SuperAdminInitializer initializer) {
        initializer.run(new DefaultApplicationArguments());
    }

    @Test
    void createsSuperAdminWhenNoneExists() {
        when(encoder.encode(anyString())).thenReturn("hash");

        run(initializer("Super@Example.com", GOOD_PASSWORD));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals(Role.SUPER_ADMIN, saved.getValue().getRole());
        assertEquals("super@example.com", saved.getValue().getEmail()); // huruf kecil
    }

    @Test
    void skipsWhenSuperAdminAlreadyExists() {
        when(users.existsByRole(Role.SUPER_ADMIN)).thenReturn(true);

        run(initializer("super@example.com", GOOD_PASSWORD));

        verify(users, never()).save(any());
    }

    @Test
    void skipsWhenNotConfigured() {
        run(initializer("", ""));

        verify(users, never()).save(any());
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(IllegalStateException.class,
                () -> run(initializer("super@example.com", "pendek")));
        verify(users, never()).save(any());
    }

    @Test
    void doesNotPromoteExistingAccount() {
        when(users.existsByEmail("super@example.com")).thenReturn(true);

        run(initializer("super@example.com", GOOD_PASSWORD));

        verify(users, never()).save(any());
    }
}