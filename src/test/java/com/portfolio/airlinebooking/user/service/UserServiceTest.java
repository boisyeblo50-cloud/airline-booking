package com.portfolio.airlinebooking.user.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
    @Test
    void listMapsUsersToProfiles() {
        UserRepository repo = mock(UserRepository.class);
        var user = new com.portfolio.airlinebooking.user.entity.User(
                "a@example.com", "hash", "Ani", com.portfolio.airlinebooking.user.entity.Role.ADMIN);
        when(repo.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(user)));

        var page = new UserService(repo).list(0, 20);

        org.junit.jupiter.api.Assertions.assertEquals(1, page.totalElements());
        org.junit.jupiter.api.Assertions.assertEquals("Ani", page.content().get(0).fullName());
    }

}
