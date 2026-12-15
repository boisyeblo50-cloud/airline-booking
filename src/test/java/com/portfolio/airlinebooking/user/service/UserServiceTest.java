package com.portfolio.airlinebooking.user.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.repository.UserRepository;

class UserServiceTest {

    @Test // Mock repository mengembalikan Optional kosong
    void unknownUserIsRejected() {
        var service = new UserService(mock(UserRepository.class));

        assertThrows(UnauthorizedException.class,
                () -> service.getProfile(UUID.randomUUID()));
    }
}