package com.portfolio.airlinebooking.airline.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.portfolio.airlinebooking.airline.dto.AirlineResponse;
import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.entity.Airline;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;
import com.portfolio.airlinebooking.airline.repository.AirlineRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import com.portfolio.airlinebooking.support.AbstractIntegrationTest;

import java.util.List;
import com.portfolio.airlinebooking.airline.dto.AirlineSearchCriteria;

// Menguji maskapai terhadap PostgreSQL sungguhan.
class AirlineServiceIntegrationTest extends AbstractIntegrationTest {

    // Kode yang sudah dipakai di kelas ini. "3K" dicadangkan untuk test yang memakai angka.
    private static final Set<String> USED_CODES = ConcurrentHashMap.newKeySet();

    static {
        USED_CODES.add("3K");
    }

    @Autowired private AirlineService service;
    @Autowired private AirlineRepository airlines;

    // Kode IATA 2 huruf yang dijamin belum dipakai test lain di kelas ini.
    // Hanya ada 676 kombinasi, jadi pengundian acak murni bisa bentrok dan membuat test kadang gagal.
    private static String uniqueIata() {
        while (true) {
            String code = "" + (char) ('A' + ThreadLocalRandom.current().nextInt(26))
                    + (char) ('A' + ThreadLocalRandom.current().nextInt(26));
            if (USED_CODES.add(code)) {
                return code;
            }
        }
    }

    private CreateAirlineRequest request(String iata, String icao) {
        return new CreateAirlineRequest(iata, icao, "Maskapai Uji", "ID", null);
    }

    // ---------- create ----------

    @Test
    void createsAirlineWithNormalizedCodes() {
        String iata = uniqueIata();

        AirlineResponse created = service.create(request(iata.toLowerCase(), null));

        assertNotNull(created.id());
        assertEquals(iata, created.iataCode());
        assertEquals(AirlineStatus.ACTIVE, created.status());
        assertEquals(0L, created.version());
        assertTrue(airlines.existsByIataCode(iata));
    }

    @Test
    void duplicateIataIsRejected() {
        String iata = uniqueIata();
        service.create(request(iata, null));

        assertThrows(ConflictException.class, () -> service.create(request(iata, null)));
    }

    @Test // banyak maskapai tanpa ICAO boleh ada (NULL tidak dianggap sama)
    void airlinesWithoutIcaoCanCoexist() {
        service.create(request(uniqueIata(), null));

        assertDoesNotThrow(() -> service.create(request(uniqueIata(), null)));
    }

    @Test // kode IATA boleh memuat angka, contoh 3K
    void iataCodeMayContainDigits() {
        AirlineResponse created = service.create(request("3k", null));

        assertEquals("3K", created.iataCode());
    }

    @Test // aturan dijaga database walau service dilewati
    void databaseRejectsLowercaseIata() {
        Airline invalid = new Airline("ab", null, "X", "ID", AirlineStatus.ACTIVE);

        assertThrows(DataIntegrityViolationException.class, () -> airlines.saveAndFlush(invalid));
    }

    // ---------- getById ----------

    @Test // data yang dibuat bisa dibaca kembali dari PostgreSQL
    void getByIdReturnsStoredAirline() {
        String iata = uniqueIata();
        AirlineResponse created = service.create(request(iata, null));

        AirlineResponse found = service.getById(created.id(), false);

        assertEquals(created.id(), found.id());
        assertEquals(iata, found.iataCode());
        assertEquals("Maskapai Uji", found.name());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        assertThrows(ResourceNotFoundException.class, () -> service.getById(UUID.randomUUID(), true));
    }

    @Test // peran terbatas tidak melihat INACTIVE, pengelola melihatnya
    void nonManagerCannotGetInactiveAirline() {
        AirlineResponse created = service.create(new CreateAirlineRequest(
                uniqueIata(), null, "Maskapai Nonaktif", "ID", AirlineStatus.INACTIVE));

        assertThrows(ResourceNotFoundException.class, () -> service.getById(created.id(), false));
        assertEquals(AirlineStatus.INACTIVE, service.getById(created.id(), true).status());
    }

    // ---------- search ----------

    // Penanda unik di nama maskapai supaya hasil pencarian tidak tercampur test lain
    private static String marker() {
        StringBuilder sb = new StringBuilder("Zq");
        for (int i = 0; i < 8; i++) {
            sb.append((char) ('A' + ThreadLocalRandom.current().nextInt(26)));
        }
        return sb.toString();
    }

    private CreateAirlineRequest named(String name, String countryCode, AirlineStatus status) {
        return new CreateAirlineRequest(uniqueIata(), null, name, countryCode, status);
    }

    private AirlineSearchCriteria find(String q, AirlineStatus status, String countryCode,
                                       int page, int size, String sortBy, String direction) {
        return new AirlineSearchCriteria(q, status, countryCode, page, size, sortBy, direction);
    }

    @Test
    void searchIsCaseInsensitive() {
        String marker = marker();
        service.create(named(marker + "-A", "ID", null));

        assertEquals(1, service.search(find(marker.toLowerCase(), null, null, 0, 20, "name", "asc"), true).totalElements());
        assertEquals(1, service.search(find(marker.toUpperCase(), null, null, 0, 20, "name", "asc"), true).totalElements());
    }

    @Test // % dan _ dianggap huruf biasa, bukan wildcard
    void wildcardCharactersAreLiterals() {
        service.create(named(marker() + "-A", "ID", null));

        assertEquals(0, service.search(find("%", null, null, 0, 20, "name", "asc"), true).totalElements());
        assertEquals(0, service.search(find("_", null, null, 0, 20, "name", "asc"), true).totalElements());
    }

    @Test
    void filtersByStatus() {
        String marker = marker();
        service.create(named(marker + "-A", "ID", AirlineStatus.ACTIVE));
        service.create(named(marker + "-B", "ID", AirlineStatus.INACTIVE));

        var inactive = service.search(find(marker, AirlineStatus.INACTIVE, null, 0, 20, "name", "asc"), true);

        assertEquals(1, inactive.totalElements());
        assertEquals(marker + "-B", inactive.content().get(0).name());
    }

    @Test // kode negara huruf kecil dinormalkan
    void filtersByCountry() {
        String marker = marker();
        service.create(named(marker + "-A", "ID", null));
        service.create(named(marker + "-B", "SG", null));

        var singapore = service.search(find(marker, null, "sg", 0, 20, "name", "asc"), true);

        assertEquals(1, singapore.totalElements());
        assertEquals(marker + "-B", singapore.content().get(0).name());
    }

    @Test
    void sortsByNameDescending() {
        String marker = marker();
        service.create(named(marker + "-B", "ID", null));
        service.create(named(marker + "-A", "ID", null));
        service.create(named(marker + "-C", "ID", null));

        var page = service.search(find(marker, null, null, 0, 20, "name", "desc"), true);

        assertEquals(List.of(marker + "-C", marker + "-B", marker + "-A"),
                page.content().stream().map(AirlineResponse::name).toList());
    }

    @Test
    void paginatesResults() {
        String marker = marker();
        for (String suffix : List.of("-A", "-B", "-C")) {
            service.create(named(marker + suffix, "ID", null));
        }

        var first = service.search(find(marker, null, null, 0, 2, "name", "asc"), true);
        var second = service.search(find(marker, null, null, 1, 2, "name", "asc"), true);

        assertEquals(3, first.totalElements());
        assertEquals(2, first.totalPages());
        assertEquals(2, first.content().size());
        assertEquals(1, second.content().size());
    }

    @Test // peran terbatas hanya melihat ACTIVE; pengelola melihat dua-duanya
    void nonManagerSeesOnlyActiveAirlines() {
        String marker = marker();
        service.create(named(marker + "-A", "ID", AirlineStatus.ACTIVE));
        service.create(named(marker + "-B", "ID", AirlineStatus.INACTIVE));

        var restricted = service.search(find(marker, null, null, 0, 20, "name", "asc"), false);
        var full = service.search(find(marker, null, null, 0, 20, "name", "asc"), true);
        var askingInactive = service.search(find(marker, AirlineStatus.INACTIVE, null, 0, 20, "name", "asc"), false);

        assertEquals(1, restricted.totalElements());
        assertEquals(marker + "-A", restricted.content().get(0).name());
        assertEquals(2, full.totalElements());
        assertEquals(0, askingInactive.totalElements());
    }
}