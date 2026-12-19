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
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.portfolio.airlinebooking.airline.dto.AirlineSearchCriteria;
import com.portfolio.airlinebooking.airline.repository.AirlineSpecifications;
import com.portfolio.airlinebooking.common.dto.PageResponse;

import java.util.UUID;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;

@Service // tempat aturan bisnis
public class AirlineService {

    private final AirlineRepository airlines;
    private static final int MAX_SIZE = 100;
    private static final int MAX_QUERY_LENGTH = 100;
    private static final Set<String> SORTABLE = Set.of("iataCode", "name", "countryCode", "createdAt");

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


    @Transactional(readOnly = true) // tanpa pembatasan: untuk pemakaian internal
    public PageResponse<AirlineResponse> search(AirlineSearchCriteria c) {
        return search(c, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<AirlineResponse> search(AirlineSearchCriteria c, boolean canSeeInactive) {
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
        if (!canSeeInactive && c.status() == AirlineStatus.INACTIVE) {
            return new PageResponse<>(List.of(), pageable.getPageNumber(), pageable.getPageSize(), 0, 0);
        }
        AirlineStatus status = canSeeInactive ? c.status() : AirlineStatus.ACTIVE;

        Page<Airline> result = airlines.findAll(
                AirlineSpecifications.matching(q, status, country), pageable);
        return PageResponse.from(result.map(AirlineResponse::from));
    }
}