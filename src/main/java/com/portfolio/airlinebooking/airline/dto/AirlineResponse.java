package com.portfolio.airlinebooking.airline.dto;

import java.time.Instant;
import java.util.UUID;

import com.portfolio.airlinebooking.airline.entity.Airline;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;

// Data maskapai yang dikirim ke client. version dibutuhkan saat PUT dan PATCH nanti.
public record AirlineResponse(UUID id, String iataCode, String icaoCode, String name,
                              String countryCode, AirlineStatus status, Instant createdAt, Instant updatedAt,
                              Long version) {

    public static AirlineResponse from(Airline a) {
        return new AirlineResponse(a.getId(), a.getIataCode(), a.getIcaoCode(), a.getName(),
                a.getCountryCode(), a.getStatus(), a.getCreatedAt(), a.getUpdatedAt(), a.getVersion());
    }
}