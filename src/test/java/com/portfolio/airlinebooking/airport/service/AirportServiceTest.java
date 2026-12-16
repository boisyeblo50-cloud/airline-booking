package com.portfolio.airlinebooking.airport.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.Optional;
import java.util.UUID;
import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.airport.repository.AirportRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.mockito.ArgumentCaptor;
import com.portfolio.airlinebooking.airport.dto.AirportSearchCriteria;

class AirportServiceTest {

    private final AirportRepository repo = mock(AirportRepository.class);
    private final AirportService service = new AirportService(repo);

    private CreateAirportRequest request(String iata, String icao) {
        return new CreateAirportRequest(iata, icao, " Domine Eduard Osok ", "Sorong", "id",
                "Asia/Jayapura", null);
    }

    @Test // huruf kecil dinormalkan, status default ACTIVE, nama dirapikan
    void normalizesCodesAndDefaultsStatus() {
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(request("soq", "wass"));

        ArgumentCaptor<Airport> saved = ArgumentCaptor.forClass(Airport.class);
        verify(repo).saveAndFlush(saved.capture());
        assertEquals("SOQ", saved.getValue().getIataCode());
        assertEquals("WASS", saved.getValue().getIcaoCode());
        assertEquals("ID", saved.getValue().getCountryCode());
        assertEquals("Domine Eduard Osok", saved.getValue().getName());
        assertEquals(AirportStatus.ACTIVE, saved.getValue().getStatus());
    }

    @Test
    void rejectsDuplicateIata() {
        when(repo.existsByIataCode("SOQ")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request("soq", null)));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicateIcao() {
        when(repo.existsByIcaoCode("WASS")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request("soq", "wass")));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test // ICAO kosong: tidak ada pengecekan ICAO
    void skipsIcaoCheckWhenAbsent() {
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(request("soq", null));

        verify(repo, never()).existsByIcaoCode(anyString());
    }

    @Test // data ada: dipetakan ke respons
    void getByIdReturnsMappedAirport() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(new Airport("SOQ", "WASS",
                "Domine Eduard Osok", "Sorong", "ID", "Asia/Jayapura", AirportStatus.ACTIVE)));

        var response = service.getById(id);

        assertEquals("SOQ", response.iataCode());
        assertEquals("Sorong", response.city());
    }

    @Test // data tidak ada: ResourceNotFoundException
    void getByIdThrowsWhenMissing() {
        when(repo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(UUID.randomUUID()));
    }

    private AirportSearchCriteria criteria(String countryCode, int page, int size,
                                           String sortBy, String direction) {
        return new AirportSearchCriteria(null, null, countryCode, page, size, sortBy, direction);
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
}