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
}