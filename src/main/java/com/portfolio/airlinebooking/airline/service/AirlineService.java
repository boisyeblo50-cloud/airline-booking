package com.portfolio.airlinebooking.airline.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.airlinebooking.airline.dto.AirlineResponse;
import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.entity.Airline;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;
import com.portfolio.airlinebooking.airline.repository.AirlineRepository;
import com.portfolio.airlinebooking.common.exception.ConflictException;

import java.util.UUID;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;

@Service // tempat aturan bisnis
public class AirlineService {

    private final AirlineRepository airlines;

    public AirlineService(AirlineRepository airlines) {
        this.airlines = airlines;
    }

    @Transactional
    public AirlineResponse create(CreateAirlineRequest request) {
        // Normalisasi: kode selalu kapital
        String iata = request.iataCode().toUpperCase(Locale.ROOT);
        String icao = request.icaoCode() == null ? null : request.icaoCode().toUpperCase(Locale.ROOT);

        // Pemeriksaan awal untuk pesan error yang jelas
        if (airlines.existsByIataCode(iata)) {
            throw new ConflictException("Kode IATA sudah terdaftar");
        }
        if (icao != null && airlines.existsByIcaoCode(icao)) {
            throw new ConflictException("Kode ICAO sudah terdaftar");
        }

        AirlineStatus status = request.status() == null ? AirlineStatus.ACTIVE : request.status();
        try {
            Airline saved = airlines.saveAndFlush(new Airline(iata, icao,
                    request.name().trim(), request.countryCode().toUpperCase(Locale.ROOT), status));
            return AirlineResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            // Dua request bersamaan bisa lolos pemeriksaan di atas; UNIQUE di database menahannya
            throw new ConflictException("Kode IATA atau ICAO sudah terdaftar");
        }
    }

    @Transactional(readOnly = true) // tanpa pembatasan: untuk pemakaian internal
    public AirlineResponse getById(UUID id) {
        return getById(id, true);
    }

    @Transactional(readOnly = true)
    public AirlineResponse getById(UUID id, boolean canSeeInactive) {
        // Maskapai INACTIVE bagi peran terbatas diperlakukan seperti tidak ada (404),
        // bukan 403, supaya keberadaannya tidak terbongkar.
        return airlines.findById(id)
                .filter(a -> canSeeInactive || a.getStatus() == AirlineStatus.ACTIVE)
                .map(AirlineResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Maskapai tidak ditemukan"));
    }
}