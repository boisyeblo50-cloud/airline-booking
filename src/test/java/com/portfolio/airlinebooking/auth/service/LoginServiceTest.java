package com.portfolio.airlinebooking.auth.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.portfolio.airlinebooking.auth.dto.LoginRequest;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

// Menguji LoginService tanpa database (semua dependency ditiru)
class LoginServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final LoginService service = new LoginService(
            users, mock(PasswordEncoder.class), mock(TokenService.class),
            mock(RefreshTokenService.class)); // argumen ke-4
    private final LoginRequest request = new LoginRequest("budi@example.com", "salah");

    @Test
    void unknownEmailIsRejected() {
        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }

    @Test
    void wrongPasswordIsRejected() {
        when(users.findByEmail("budi@example.com")).thenReturn(Optional.of(mock(User.class)));
        assertThrows(UnauthorizedException.class, () -> service.login(request));
    }
}