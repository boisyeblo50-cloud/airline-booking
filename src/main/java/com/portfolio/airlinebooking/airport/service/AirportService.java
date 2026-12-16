package com.portfolio.airlinebooking.airport.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.airlinebooking.airport.dto.AirportResponse;
import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.airport.repository.AirportRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;

import java.util.UUID;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;

@Service // tempat aturan bisnis
public class AirportService {

    private final AirportRepository airports;

    public AirportService(AirportRepository airports) {
        this.airports = airports;
    }

    @Transactional
    public AirportResponse create(CreateAirportRequest request) {
        // Normalisasi: kode selalu kapital
        String iata = request.iataCode().toUpperCase(Locale.ROOT);
        String icao = request.icaoCode() == null ? null : request.icaoCode().toUpperCase(Locale.ROOT);

        // Pemeriksaan awal untuk pesan error yang jelas
        if (airports.existsByIataCode(iata)) {
            throw new ConflictException("Kode IATA sudah terdaftar");
        }
        if (icao != null && airports.existsByIcaoCode(icao)) {
            throw new ConflictException("Kode ICAO sudah terdaftar");
        }

        AirportStatus status = request.status() == null ? AirportStatus.ACTIVE : request.status();
        try {
            Airport saved = airports.saveAndFlush(new Airport(iata, icao,
                    request.name().trim(), request.city().trim(),
                    request.countryCode().toUpperCase(Locale.ROOT), request.timeZone(), status));
            return AirportResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            // Dua request bersamaan bisa lolos pemeriksaan di atas; UNIQUE di database menahannya
            throw new ConflictException("Kode IATA atau ICAO sudah terdaftar");
        }
    }

    @Transactional(readOnly = true) // hanya membaca
    public AirportResponse getById(UUID id) {
        // Pesan tidak menyertakan input pengguna, supaya tidak memantulkan data yang dikirim
        return airports.findById(id)
                .map(AirportResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Bandara tidak ditemukan"));
    }
}