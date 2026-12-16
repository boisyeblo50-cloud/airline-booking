package com.portfolio.airlinebooking.airport.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.portfolio.airlinebooking.airport.entity.Airport;

// JpaSpecificationExecutor menambah findAll(Specification, Pageable) untuk filter dinamis.
public interface AirportRepository
        extends JpaRepository<Airport, UUID>, JpaSpecificationExecutor<Airport> {
    boolean existsByIataCode(String iataCode);
    boolean existsByIcaoCode(String icaoCode);
}