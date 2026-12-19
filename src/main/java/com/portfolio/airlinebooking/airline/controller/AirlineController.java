package com.portfolio.airlinebooking.airline.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.portfolio.airlinebooking.airline.dto.AirlineResponse;
import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.service.AirlineService;

import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;

import com.portfolio.airlinebooking.airline.dto.AirlineSearchCriteria;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;
import com.portfolio.airlinebooking.common.dto.PageResponse;

import org.springframework.security.core.Authentication;
import com.portfolio.airlinebooking.common.security.CatalogVisibility;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/airlines")
public class AirlineController {

    private final AirlineService service;

    public AirlineController(AirlineService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLIGHT_MANAGER')") // role lain: 403
    public ResponseEntity<AirlineResponse> create(@Valid @RequestBody CreateAirlineRequest request) {
        AirlineResponse created = service.create(request);
        // Header Location menunjuk ke GET /api/v1/airlines/{id} (dikerjakan di endpoint berikutnya)
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    // Tanpa @PreAuthorize: SecurityConfig mewajibkan token, dan semua peran boleh membaca.
    // Hak melihat maskapai INACTIVE ditentukan oleh peran.
    public AirlineResponse getById(@PathVariable UUID id, Authentication authentication) {
        return service.getById(id, CatalogVisibility.canSeeInactive(authentication));
    }

    @GetMapping
    // Semua user yang login boleh melihat daftar (SecurityConfig sudah mewajibkan token)
    public PageResponse<AirlineResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) AirlineStatus status,
            @RequestParam(required = false) String countryCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "iataCode") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Authentication authentication) {
        return service.search(new AirlineSearchCriteria(
                        q, status, countryCode, page, size, sortBy, direction),
                CatalogVisibility.canSeeInactive(authentication));
    }
}