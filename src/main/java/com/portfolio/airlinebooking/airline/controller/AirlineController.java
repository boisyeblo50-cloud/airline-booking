package com.portfolio.airlinebooking.airline.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.portfolio.airlinebooking.airline.dto.AirlineResponse;
import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.service.AirlineService;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
}