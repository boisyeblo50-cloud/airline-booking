package com.portfolio.airlinebooking.airport.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;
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
import org.springframework.test.util.ReflectionTestUtils;
import com.portfolio.airlinebooking.airport.dto.UpdateAirportRequest;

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

    // Bandara tersimpan dengan version tertentu (field ini diisi JPA, jadi diatur lewat refleksi)
    private Airport existing(String icao, Long version) {
        Airport airport = new Airport("SOQ", icao, "Nama Lama", "Kota Lama", "ID",
                "Asia/Jayapura", AirportStatus.ACTIVE);
        ReflectionTestUtils.setField(airport, "version", version);
        return airport;
    }

    private UpdateAirportRequest updateRequest(String icao, Long version) {
        return new UpdateAirportRequest(icao, " Nama Baru ", "Kota Baru", "id", "Asia/Makassar", version);
    }

    @Test // data berubah, kode dinormalkan, IATA dan status tetap
    void updateChangesFieldsAndKeepsIataAndStatus() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing(null, 3L)));
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.update(id, updateRequest("wass", 3L));

        assertEquals("Nama Baru", response.name());
        assertEquals("WASS", response.icaoCode());
        assertEquals("ID", response.countryCode());
        assertEquals("SOQ", response.iataCode());
        assertEquals(AirportStatus.ACTIVE, response.status());
    }

    @Test // versi client lebih lama daripada database
    void updateRejectsStaleVersion() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing(null, 3L)));

        assertThrows(ConflictException.class, () -> service.update(id, updateRequest(null, 2L)));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsUnknownAirport() {
        when(repo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(UUID.randomUUID(), updateRequest(null, 0L)));
    }

    @Test // ICAO milik bandara lain
    void updateRejectsIcaoUsedByAnotherAirport() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing("WAAA", 1L)));
        when(repo.existsByIcaoCode("WASS")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.update(id, updateRequest("wass", 1L)));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test // ICAO milik bandara ini sendiri: tidak perlu dicek ke database
    void updateAllowsKeepingOwnIcao() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing("WASS", 1L)));
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        service.update(id, updateRequest("wass", 1L));

        verify(repo, never()).existsByIcaoCode(anyString());
    }

    // ---------- changeStatus ----------

    @Test
    void changeStatusDeactivatesAirport() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing("WASS", 2L)));
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.changeStatus(id,
                new ChangeAirportStatusRequest(AirportStatus.INACTIVE, 2L));

        assertEquals(AirportStatus.INACTIVE, response.status());
        assertEquals("Nama Lama", response.name()); // data lain tidak berubah
    }

    @Test
    void changeStatusRejectsStaleVersion() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing(null, 3L)));

        assertThrows(ConflictException.class, () -> service.changeStatus(id,
                new ChangeAirportStatusRequest(AirportStatus.INACTIVE, 2L)));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void changeStatusRejectsUnknownAirport() {
        when(repo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.changeStatus(UUID.randomUUID(),
                new ChangeAirportStatusRequest(AirportStatus.INACTIVE, 0L)));
    }

    @Test // status yang sama dengan yang tersimpan: tetap sukses
    void changeStatusToSameValueSucceeds() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing(null, 1L))); // status awal ACTIVE
        when(repo.saveAndFlush(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.changeStatus(id,
                new ChangeAirportStatusRequest(AirportStatus.ACTIVE, 1L));

        assertEquals(AirportStatus.ACTIVE, response.status());
    }

    // ---------- visibilitas ----------

    private Airport inactiveAirport() {
        Airport airport = existing(null, 1L);
        airport.changeStatus(AirportStatus.INACTIVE);
        return airport;
    }

    @Test // peran terbatas: bandara INACTIVE dianggap tidak ada
    void getByIdHidesInactiveFromNonManagers() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(inactiveAirport()));

        assertThrows(ResourceNotFoundException.class, () -> service.getById(id, false));
    }

    @Test
    void getByIdShowsInactiveToManagers() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(inactiveAirport()));

        assertEquals(AirportStatus.INACTIVE, service.getById(id, true).status());
    }

    @Test
    void getByIdShowsActiveToEveryone() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.of(existing(null, 1L)));

        assertEquals(AirportStatus.ACTIVE, service.getById(id, false).status());
    }

    @Test // meminta INACTIVE sebagai peran terbatas: kosong, dan database tidak ditanyai
    void searchReturnsEmptyWhenNonManagerAsksForInactive() {
        var criteria = new AirportSearchCriteria(null, AirportStatus.INACTIVE, null, 0, 20, "name", "asc");

        var page = service.search(criteria, false);

        assertEquals(0, page.totalElements());
        assertTrue(page.content().isEmpty());
        verify(repo, never()).findAll(any(Specification.class), any(Pageable.class));
    }
}