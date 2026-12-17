package com.portfolio.airlinebooking.airline.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.portfolio.airlinebooking.airline.entity.Airline;

public interface AirlineRepository extends JpaRepository<Airline, UUID> {
    boolean existsByIataCode(String iataCode);
    boolean existsByIcaoCode(String icaoCode);
}