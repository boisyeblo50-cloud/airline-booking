package com.portfolio.airlinebooking.airport.dto;

import com.portfolio.airlinebooking.airport.entity.AirportStatus;

import jakarta.validation.constraints.NotNull;

// Input perubahan status bandara. Hanya dua field: status baru dan versi data yang dilihat client.
public record ChangeAirportStatusRequest(
        @NotNull AirportStatus status,
        @NotNull Long version) {
}