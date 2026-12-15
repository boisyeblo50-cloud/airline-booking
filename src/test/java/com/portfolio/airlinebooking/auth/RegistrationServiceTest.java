package com.portfolio.airlinebooking.auth;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.portfolio.airlinebooking.auth.dto.RegisterRequest;
import com.portfolio.airlinebooking.auth.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.user.repository.UserRepository;

class RegistrationServiceTest {

    @Test // Repository tiruan (Mockito), tanpa database
    void rejectsDuplicateEmailIgnoringCase() {
        UserRepository users = mock(UserRepository.class);
        when(users.existsByEmail("budi@example.com")).thenReturn(true);
        var service = new RegistrationService(users, mock(PasswordEncoder.class));

        assertThrows(ConflictException.class, () -> service.register(
                new RegisterRequest("BUDI@example.com", "Rahasia123!", "Budi")));
        verify(users, never()).saveAndFlush(any()); // Tidak boleh menyimpan
    }
}