package com.portfolio.airlinebooking.airport.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.airport.repository.AirportRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;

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
}