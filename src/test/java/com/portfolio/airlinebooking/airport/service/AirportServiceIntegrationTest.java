package com.portfolio.airlinebooking.airport.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ThreadLocalRandom;

import com.portfolio.airlinebooking.airport.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.airport.repository.AirportRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.support.AbstractIntegrationTest;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.springframework.dao.OptimisticLockingFailureException;

// Menguji pembuatan bandara terhadap PostgreSQL sungguhan.
class AirportServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private AirportService service;
    @Autowired private AirportRepository airports;

    // Kode acak supaya antar test tidak bentrok di database yang sama
    private static String randomLetters(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((char) ('A' + ThreadLocalRandom.current().nextInt(26)));
        }
        return sb.toString();
    }

    private CreateAirportRequest request(String iata, String icao) {
        return new CreateAirportRequest(iata, icao, "Bandara Uji", "Kota Uji", "ID",
                "Asia/Jayapura", null);
    }

    @Test
    void createsAirportWithNormalizedCodes() {
        String iata = randomLetters(3);

        AirportResponse created = service.create(request(iata.toLowerCase(), null));

        assertNotNull(created.id());
        assertEquals(iata, created.iataCode());
        assertEquals(AirportStatus.ACTIVE, created.status());
        assertTrue(airports.existsByIataCode(iata));
    }

    @Test
    void duplicateIataIsRejected() {
        String iata = randomLetters(3);
        service.create(request(iata, null));

        assertThrows(ConflictException.class, () -> service.create(request(iata, null)));
    }

    @Test // banyak bandara tanpa ICAO boleh ada (NULL tidak dianggap sama)
    void airportsWithoutIcaoCanCoexist() {
        service.create(request(randomLetters(3), null));

        assertDoesNotThrow(() -> service.create(request(randomLetters(3), null)));
    }

    @Test // aturan dijaga database walau service dilewati
    void databaseRejectsLowercaseIata() {
        Airport invalid = new Airport("abc", null, "X", "Y", "ID", "Asia/Jakarta", AirportStatus.ACTIVE);

        assertThrows(DataIntegrityViolationException.class, () -> airports.saveAndFlush(invalid));
    }

    @Test // data yang dibuat bisa dibaca kembali dari PostgreSQL
    void getByIdReturnsStoredAirport() {
        String iata = randomLetters(3);
        AirportResponse created = service.create(request(iata, null));

        AirportResponse found = service.getById(created.id());

        assertEquals(created.id(), found.id());
        assertEquals(iata, found.iataCode());
        assertEquals("Bandara Uji", found.name());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        assertThrows(ResourceNotFoundException.class, () -> service.getById(UUID.randomUUID()));
    }

    private static String marker() {
        return "Zq" + randomLetters(8); // penanda unik supaya hasil tidak tercampur test lain
    }

    private CreateAirportRequest named(String name, AirportStatus status) {
        return new CreateAirportRequest(randomLetters(3), null, name, "Kota Uji", "ID",
                "Asia/Jayapura", status);
    }

    private AirportSearchCriteria find(String q, AirportStatus status, int page, int size,
                                       String sortBy, String direction) {
        return new AirportSearchCriteria(q, status, null, page, size, sortBy, direction);
    }

    @Test
    void searchIsCaseInsensitive() {
        String marker = marker();
        service.create(named(marker + "-A", null));

        assertEquals(1, service.search(find(marker.toLowerCase(), null, 0, 20, "name", "asc")).totalElements());
        assertEquals(1, service.search(find(marker.toUpperCase(), null, 0, 20, "name", "asc")).totalElements());
    }

    @Test // % dan _ dianggap huruf biasa, bukan wildcard
    void wildcardCharactersAreLiterals() {
        service.create(named(marker() + "-A", null));

        assertEquals(0, service.search(find("%", null, 0, 20, "name", "asc")).totalElements());
        assertEquals(0, service.search(find("_", null, 0, 20, "name", "asc")).totalElements());
    }

    @Test
    void filtersByStatus() {
        String marker = marker();
        service.create(named(marker + "-A", AirportStatus.ACTIVE));
        service.create(named(marker + "-B", AirportStatus.INACTIVE));

        var inactive = service.search(find(marker, AirportStatus.INACTIVE, 0, 20, "name", "asc"));

        assertEquals(1, inactive.totalElements());
        assertEquals(marker + "-B", inactive.content().get(0).name());
    }

    @Test
    void sortsByNameDescending() {
        String marker = marker();
        service.create(named(marker + "-B", null));
        service.create(named(marker + "-A", null));
        service.create(named(marker + "-C", null));

        var page = service.search(find(marker, null, 0, 20, "name", "desc"));

        assertEquals(List.of(marker + "-C", marker + "-B", marker + "-A"),
                page.content().stream().map(AirportResponse::name).toList());
    }

    @Test
    void paginatesResults() {
        String marker = marker();
        for (String suffix : List.of("-A", "-B", "-C")) {
            service.create(named(marker + suffix, null));
        }

        var first = service.search(find(marker, null, 0, 2, "name", "asc"));
        var second = service.search(find(marker, null, 1, 2, "name", "asc"));

        assertEquals(3, first.totalElements());
        assertEquals(2, first.totalPages());
        assertEquals(2, first.content().size());
        assertEquals(1, second.content().size());
    }

    private UpdateAirportRequest updateRequest(String icao, String name, Long version) {
        return new UpdateAirportRequest(icao, name, "Kota Baru", "id", "Asia/Makassar", version);
    }

    @Test // perubahan tersimpan di PostgreSQL, version naik, IATA tetap
    void updatePersistsChangesAndIncrementsVersion() {
        String iata = randomLetters(3);
        AirportResponse created = service.create(request(iata, null));

        AirportResponse updated = service.update(created.id(),
                updateRequest(null, "Nama Setelah Diubah", created.version()));

        assertEquals("Nama Setelah Diubah", updated.name());
        assertEquals(created.version() + 1, updated.version());
        assertEquals(iata, updated.iataCode());
        assertEquals("Nama Setelah Diubah", service.getById(created.id()).name());
    }

    @Test // versi lama ditolak setelah data berubah
    void staleVersionIsRejected() {
        AirportResponse created = service.create(request(randomLetters(3), null));
        service.update(created.id(), updateRequest(null, "Perubahan Pertama", created.version()));

        assertThrows(ConflictException.class,
                () -> service.update(created.id(), updateRequest(null, "Perubahan Kedua", created.version())));
    }

    @Test // ICAO unik antar bandara
    void icaoCannotBeTakenFromAnotherAirport() {
        String icao = randomLetters(4);
        service.create(request(randomLetters(3), icao));
        AirportResponse other = service.create(request(randomLetters(3), null));

        assertThrows(ConflictException.class,
                () -> service.update(other.id(), updateRequest(icao, "Nama Lain", other.version())));
    }

    @Test // dua penyunting bersamaan dengan version sama: hanya satu yang menang
    void concurrentUpdatesAllowOnlyOneWinner() throws Exception {
        AirportResponse created = service.create(request(randomLetters(3), null));
        int threads = 2;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            String name = "Penyunting-" + i;
            Callable<Boolean> task = () -> {
                ready.countDown();
                go.await(); // keduanya dilepas bersamaan
                try {
                    service.update(created.id(), updateRequest(null, name, created.version()));
                    return true;
                } catch (ConflictException | OptimisticLockingFailureException ex) {
                    return false; // kalah
                }
            };
            results.add(pool.submit(task));
        }
        ready.await();
        go.countDown();
        int winners = 0;
        for (Future<Boolean> result : results) {
            if (result.get(30, TimeUnit.SECONDS)) {
                winners++;
            }
        }
        pool.shutdown();

        assertEquals(1, winners);
    }

    // ---------- changeStatus ----------

    @Test // status tersimpan di PostgreSQL, version naik, data lain tetap
    void changeStatusPersistsAndIncrementsVersion() {
        AirportResponse created = service.create(request(randomLetters(3), null));

        AirportResponse inactive = service.changeStatus(created.id(),
                new ChangeAirportStatusRequest(AirportStatus.INACTIVE, created.version()));

        assertEquals(AirportStatus.INACTIVE, inactive.status());
        assertEquals(created.version() + 1, inactive.version());
        assertEquals("Bandara Uji", inactive.name());
        assertEquals(AirportStatus.INACTIVE, service.getById(created.id()).status());
    }

    @Test // versi lama ditolak setelah status berubah
    void changeStatusWithStaleVersionIsRejected() {
        AirportResponse created = service.create(request(randomLetters(3), null));
        service.changeStatus(created.id(),
                new ChangeAirportStatusRequest(AirportStatus.INACTIVE, created.version()));

        assertThrows(ConflictException.class, () -> service.changeStatus(created.id(),
                new ChangeAirportStatusRequest(AirportStatus.ACTIVE, created.version())));
    }

    @Test // status sama: baris tidak berubah, jadi version tetap
    void changeStatusToSameValueKeepsVersion() {
        AirportResponse created = service.create(request(randomLetters(3), null)); // ACTIVE

        AirportResponse same = service.changeStatus(created.id(),
                new ChangeAirportStatusRequest(AirportStatus.ACTIVE, created.version()));

        assertEquals(created.version(), same.version());
    }

    // ---------- visibilitas ----------

    @Test // peran terbatas hanya melihat ACTIVE; pengelola melihat dua-duanya
    void nonManagerSeesOnlyActiveAirports() {
        String marker = marker();
        service.create(named(marker + "-A", AirportStatus.ACTIVE));
        service.create(named(marker + "-B", AirportStatus.INACTIVE));

        var restricted = service.search(find(marker, null, 0, 20, "name", "asc"), false);
        var full = service.search(find(marker, null, 0, 20, "name", "asc"), true);

        assertEquals(1, restricted.totalElements());
        assertEquals(marker + "-A", restricted.content().get(0).name());
        assertEquals(2, full.totalElements());
    }

    @Test
    void nonManagerAskingForInactiveGetsEmptyPage() {
        String marker = marker();
        service.create(named(marker + "-B", AirportStatus.INACTIVE));

        assertEquals(0, service.search(find(marker, AirportStatus.INACTIVE, 0, 20, "name", "asc"), false).totalElements());
        assertEquals(1, service.search(find(marker, AirportStatus.INACTIVE, 0, 20, "name", "asc"), true).totalElements());
    }

    @Test
    void nonManagerCannotGetInactiveAirportById() {
        AirportResponse created = service.create(named(marker() + "-B", AirportStatus.INACTIVE));

        assertThrows(ResourceNotFoundException.class, () -> service.getById(created.id(), false));
        assertEquals(AirportStatus.INACTIVE, service.getById(created.id(), true).status());
    }
}