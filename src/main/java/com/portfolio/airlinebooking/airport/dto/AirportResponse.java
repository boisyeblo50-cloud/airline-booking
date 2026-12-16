package com.portfolio.airlinebooking.airport.dto;

import java.time.Instant;
import java.util.UUID;

import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;

// Data yang dikirim ke client. Dipakai ulang oleh endpoint GET dan PUT nanti.
public record AirportResponse(UUID id, String iataCode, String icaoCode, String name,
                              String city, String countryCode, String timeZone, AirportStatus status,
                              Instant createdAt) {

    public static AirportResponse from(Airport a) {
        return new AirportResponse(a.getId(), a.getIataCode(), a.getIcaoCode(), a.getName(),
                a.getCity(), a.getCountryCode(), a.getTimeZone(), a.getStatus(), a.getCreatedAt());
    }
}