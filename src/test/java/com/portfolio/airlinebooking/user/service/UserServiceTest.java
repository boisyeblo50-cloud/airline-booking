package com.portfolio.airlinebooking.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.common.exception.UnauthorizedException;
import com.portfolio.airlinebooking.user.dto.CreateStaffRequest;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

class UserServiceTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserService service = new UserService(repo, encoder);

    @Test
    void unknownUserIsRejected() {
        assertThrows(UnauthorizedException.class,
                () -> service.getProfile(UUID.randomUUID()));
    }

    @Test
    void listMapsUsersToProfiles() {
        var user = new User("a@example.com", "hash", "Ani", Role.ADMIN);

        when(repo.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        var page = service.list(0, 20);

        assertEquals(1, page.totalElements());
        assertEquals("Ani", page.content().get(0).fullName());
    }

    @Test // SUPER_ADMIN tidak boleh dibuat lewat API
    void rejectsSuperAdminRole() {
        var request = new CreateStaffRequest("a@example.com", "PasswordKuat-123", "Ani", Role.SUPER_ADMIN);
        assertThrows(IllegalArgumentException.class, () -> service.createStaff(request));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test // CUSTOMER juga tidak lewat jalur ini
    void rejectsCustomerRole() {
        var request = new CreateStaffRequest("a@example.com", "PasswordKuat-123", "Ani", Role.CUSTOMER);
        assertThrows(IllegalArgumentException.class, () -> service.createStaff(request));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(repo.existsByEmail("a@example.com")).thenReturn(true);
        var request = new CreateStaffRequest("A@example.com", "PasswordKuat-123", "Ani", Role.FLIGHT_MANAGER);
        assertThrows(ConflictException.class, () -> service.createStaff(request));
    }
}
