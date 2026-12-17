package com.portfolio.airlinebooking.airport.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.portfolio.airlinebooking.airport.dto.AirportResponse;
import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.service.AirportService;
import com.portfolio.airlinebooking.airport.dto.AirportSearchCriteria;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;
import com.portfolio.airlinebooking.common.dto.PageResponse;
import com.portfolio.airlinebooking.airport.dto.UpdateAirportRequest;
import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;
import org.springframework.security.core.Authentication;
import com.portfolio.airlinebooking.common.security.CatalogVisibility;
import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/airports")
public class AirportController {

    private final AirportService service;

    public AirportController(AirportService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLIGHT_MANAGER')") // role lain: 403
    public ResponseEntity<AirportResponse> create(@Valid @RequestBody CreateAirportRequest request) {
        AirportResponse created = service.create(request);
        // Header Location menunjuk ke GET /api/v1/airports/{id} (dikerjakan di endpoint berikutnya)
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    // Tanpa @PreAuthorize: SecurityConfig mewajibkan token, dan semua peran boleh membaca.
    // Hak melihat bandara INACTIVE ditentukan oleh peran.
    public AirportResponse getById(@PathVariable UUID id, Authentication authentication) {
        return service.getById(id, CatalogVisibility.canSeeInactive(authentication));
    }

    @GetMapping
    public PageResponse<AirportResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) AirportStatus status,
            @RequestParam(required = false) String countryCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "iataCode") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Authentication authentication) {
        return service.search(new AirportSearchCriteria(
                        q, status, countryCode, page, size, sortBy, direction),
                CatalogVisibility.canSeeInactive(authentication));
    }



    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLIGHT_MANAGER')") // role lain: 403
    public AirportResponse update(@PathVariable UUID id,
                                  @Valid @RequestBody UpdateAirportRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FLIGHT_MANAGER')") // role lain: 403
    public AirportResponse changeStatus(@PathVariable UUID id,
                                        @Valid @RequestBody ChangeAirportStatusRequest request) {
        return service.changeStatus(id, request);
    }
}