package com.portfolio.airlinebooking.airport.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.portfolio.airlinebooking.airport.entity.Airport;

public interface AirportRepository extends JpaRepository<Airport, UUID> {
    boolean existsByIataCode(String iataCode);
    boolean existsByIcaoCode(String icaoCode);
}