package com.portfolio.airlinebooking.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

class UserServiceTest {

    @Test
    void unknownUserIsRejected() {
        var service = new UserService(mock(UserRepository.class));

        assertThrows(UnauthorizedException.class,
                () -> service.getProfile(UUID.randomUUID()));
    }

    @Test
    void listMapsUsersToProfiles() {
        UserRepository repo = mock(UserRepository.class);
        var user = new User("a@example.com", "hash", "Ani", Role.ADMIN);

        when(repo.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        var page = new UserService(repo).list(0, 20);

        assertEquals(1, page.totalElements());
        assertEquals("Ani", page.content().get(0).fullName());
    }
}
