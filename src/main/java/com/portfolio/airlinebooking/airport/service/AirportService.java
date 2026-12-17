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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.portfolio.airlinebooking.airport.dto.AirportSearchCriteria;
import com.portfolio.airlinebooking.airport.repository.AirportSpecifications;
import com.portfolio.airlinebooking.common.dto.PageResponse;
import java.util.Objects;
import com.portfolio.airlinebooking.airport.dto.UpdateAirportRequest;
import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;
import java.util.UUID;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;

import java.util.List;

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

    @Transactional(readOnly = true) // tanpa pembatasan: untuk pemakaian internal
    public AirportResponse getById(UUID id) {
        return getById(id, true);
    }

    @Transactional(readOnly = true)
    public AirportResponse getById(UUID id, boolean canSeeInactive) {
        // Bandara INACTIVE bagi peran terbatas diperlakukan seperti tidak ada (404),
        // bukan 403, supaya keberadaannya tidak terbongkar.
        return airports.findById(id)
                .filter(a -> canSeeInactive || a.getStatus() == AirportStatus.ACTIVE)
                .map(AirportResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Bandara tidak ditemukan"));
    }

    private static final int MAX_SIZE = 100;
    private static final int MAX_QUERY_LENGTH = 100;
    private static final java.util.Set<String> SORTABLE =
            java.util.Set.of("iataCode", "name", "city", "createdAt");

    @Transactional(readOnly = true) // tanpa pembatasan: untuk pemakaian internal
    public PageResponse<AirportResponse> search(AirportSearchCriteria c) {
        return search(c, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<AirportResponse> search(AirportSearchCriteria c, boolean canSeeInactive) {
        String q = (c.q() == null || c.q().isBlank()) ? null : c.q().trim();
        if (q != null && q.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("Kata pencarian maksimal " + MAX_QUERY_LENGTH + " karakter");
        }
        String country = null;
        if (c.countryCode() != null && !c.countryCode().isBlank()) {
            country = c.countryCode().trim().toUpperCase(Locale.ROOT);
            if (!country.matches("^[A-Z]{2}$")) {
                throw new IllegalArgumentException("countryCode harus 2 huruf");
            }
        }

        // Daftar putih: nama kolom dari client tidak pernah dipakai langsung
        String sortBy = (c.sortBy() == null || c.sortBy().isBlank()) ? "iataCode" : c.sortBy();
        if (!SORTABLE.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy tidak didukung");
        }
        String dir = (c.direction() == null || c.direction().isBlank())
                ? "asc" : c.direction().toLowerCase(Locale.ROOT);
        Sort.Direction direction = switch (dir) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new IllegalArgumentException("direction harus asc atau desc");
        };
        // id sebagai pembeda kedua agar urutan stabil antar halaman
        Sort sort = Sort.by(direction, sortBy).and(Sort.by(Sort.Direction.ASC, "id"));
        Pageable pageable = PageRequest.of(Math.max(c.page(), 0),
                Math.min(Math.max(c.size(), 1), MAX_SIZE), sort);
        // Peran terbatas hanya boleh melihat ACTIVE. Meminta INACTIVE menghasilkan halaman kosong.
        if (!canSeeInactive && c.status() == AirportStatus.INACTIVE) {
            return new PageResponse<>(List.of(), pageable.getPageNumber(), pageable.getPageSize(), 0, 0);
        }
        AirportStatus status = canSeeInactive ? c.status() : AirportStatus.ACTIVE;

        Page<Airport> result = airports.findAll(
                AirportSpecifications.matching(q, status, country), pageable);
        return PageResponse.from(result.map(AirportResponse::from));
    }

    @Transactional
    public AirportResponse update(UUID id, UpdateAirportRequest request) {
        Airport airport = airports.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bandara tidak ditemukan"));

        // Lapis pertama: versi yang dilihat client harus sama dengan versi di database
        if (!Objects.equals(airport.getVersion(), request.version())) {
            throw new ConflictException(
                    "Data bandara sudah diubah pengguna lain. Muat ulang lalu coba lagi");
        }

        String icao = request.icaoCode() == null ? null : request.icaoCode().toUpperCase(Locale.ROOT);
        // ICAO boleh dipakai bandara ini sendiri, tetapi tidak boleh milik bandara lain
        if (icao != null && !icao.equals(airport.getIcaoCode()) && airports.existsByIcaoCode(icao)) {
            throw new ConflictException("Kode ICAO sudah terdaftar");
        }

        airport.update(icao, request.name().trim(), request.city().trim(),
                request.countryCode().toUpperCase(Locale.ROOT), request.timeZone());
        try {
            return AirportResponse.from(airports.saveAndFlush(airport));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Kode ICAO sudah terdaftar"); // dua request bersamaan
        }
    }

    @Transactional
    public AirportResponse changeStatus(UUID id, ChangeAirportStatusRequest request) {
        Airport airport = airports.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bandara tidak ditemukan"));

        // Versi yang dilihat client harus sama dengan versi di database
        if (!Objects.equals(airport.getVersion(), request.version())) {
            throw new ConflictException(
                    "Data bandara sudah diubah pengguna lain. Muat ulang lalu coba lagi");
        }

        // Status yang sama: tidak ada perubahan, Hibernate tidak mengirim UPDATE, version tetap
        airport.changeStatus(request.status());
        return AirportResponse.from(airports.saveAndFlush(airport));
    }
}

