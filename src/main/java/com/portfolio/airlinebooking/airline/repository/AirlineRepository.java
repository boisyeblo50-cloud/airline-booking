package com.portfolio.airlinebooking.airline.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.portfolio.airlinebooking.airline.entity.Airline;

// JpaSpecificationExecutor menambah findAll(Specification, Pageable) untuk filter dinamis.
public interface AirlineRepository
        extends JpaRepository<Airline, UUID>, JpaSpecificationExecutor<Airline> {
    boolean existsByIataCode(String iataCode);
    boolean existsByIcaoCode(String icaoCode);
}