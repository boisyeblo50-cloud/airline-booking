package com.portfolio.airlinebooking.airline.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.entity.Airline;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;
import com.portfolio.airlinebooking.airline.repository.AirlineRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;

import java.util.Optional;
import java.util.UUID;

import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.portfolio.airlinebooking.airline.dto.AirlineSearchCriteria;

class AirlineServiceTest {

    private final AirlineRepository repo = mock(AirlineRepository.class);
    private final AirlineService service = new AirlineService(repo);

    private CreateAirlineRequest request(String iata, String icao) {
        return new CreateAirlineRequest(iata, icao, " Garuda Indonesia ", "id", null);
    }

    @Test // huruf kecil dinormalkan, status default ACTIVE, nama dirapikan
    void normalizesCodesAndDefaultsStatus() {
        when(repo.saveAndFlush(any(Airline.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(request("ga", "gia"));

        ArgumentCaptor<Airline> saved = ArgumentCaptor.forClass(Airline.class);
        verify(repo).saveAndFlush(saved.capture());
        assertEquals("GA", saved.getValue().getIataCode());
        assertEquals("GIA", saved.getValue().getIcaoCode());
        assertEquals("ID", saved.getValue().getCountryCode());
        assertEquals("Garuda Indonesia", saved.getValue().getName());
        assertEquals(AirlineStatus.ACTIVE, saved.getValue().getStatus());
    }

    @Test
    void rejectsDuplicateIata() {
        when(repo.existsByIataCode("GA")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request("ga", null)));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicateIcao() {
        when(repo.existsByIcaoCode("GIA")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request("ga", "gia")));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test // ICAO kosong: tidak ada pengecekan ICAO
    void skipsIcaoCheckWhenAbsent() {
        when(repo.saveAndFlush(any(Airline.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(request("ga", null));

        verify(repo, never()).existsByIcaoCode(anyString());
    }

    // ---------- getById ----------

    private Airline airline(AirlineStatus status) {
        return new Airline("GA", "GIA", "Garuda Indonesia", "ID", status);
    }

    @Test
    void getByIdReturnsMappedAirline() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(airline(AirlineStatus.ACTIVE)));

        var response = service.getById(id, false);

        assertEquals("GA", response.iataCode());
        assertEquals("Garuda Indonesia", response.name());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(repo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(UUID.randomUUID(), true));
    }

    @Test // peran terbatas: maskapai INACTIVE dianggap tidak ada
    void getByIdHidesInactiveFromNonManagers() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(airline(AirlineStatus.INACTIVE)));

        assertThrows(ResourceNotFoundException.class, () -> service.getById(id, false));
    }

    @Test
    void getByIdShowsInactiveToManagers() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(airline(AirlineStatus.INACTIVE)));

        assertEquals(AirlineStatus.INACTIVE, service.getById(id, true).status());
    }

    // ---------- search ----------

    private AirlineSearchCriteria criteria(String countryCode, int page, int size,
                                           String sortBy, String direction) {
        return new AirlineSearchCriteria(null, null, countryCode, page, size, sortBy, direction);
    }

    @Test
    void rejectsUnknownSortField() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(criteria(null, 0, 20, "password", "asc")));
    }

    @Test
    void rejectsUnknownDirection() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(criteria(null, 0, 20, "name", "up")));
    }

    @Test
    void rejectsInvalidCountryCode() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(criteria("IDN", 0, 20, "name", "asc")));
    }

    @Test // page negatif dan size terlalu besar dirapikan; id ikut sebagai pengurut kedua
    void clampsPagingAndAddsStableSort() {
        when(repo.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        service.search(criteria(null, -5, 1000, "name", "desc"));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repo).findAll(any(Specification.class), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(100, captor.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, captor.getValue().getSort().getOrderFor("name").getDirection());
        assertNotNull(captor.getValue().getSort().getOrderFor("id"));
    }

    @Test // meminta INACTIVE sebagai peran terbatas: kosong, dan database tidak ditanyai
    void searchReturnsEmptyWhenNonManagerAsksForInactive() {
        var criteria = new AirlineSearchCriteria(null, AirlineStatus.INACTIVE, null, 0, 20, "name", "asc");

        var page = service.search(criteria, false);

        assertEquals(0, page.totalElements());
        assertTrue(page.content().isEmpty());
        verify(repo, never()).findAll(any(Specification.class), any(Pageable.class));
    }
}