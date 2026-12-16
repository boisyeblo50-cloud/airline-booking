package com.portfolio.airlinebooking.airport.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.portfolio.airlinebooking.airport.dto.AirportResponse;
import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.airport.repository.AirportRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;
import com.portfolio.airlinebooking.support.AbstractIntegrationTest;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import java.util.UUID;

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
}