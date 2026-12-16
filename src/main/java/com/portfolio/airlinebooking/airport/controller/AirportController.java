package com.portfolio.airlinebooking.airport.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.portfolio.airlinebooking.airport.dto.AirportResponse;
import com.portfolio.airlinebooking.airport.dto.CreateAirportRequest;
import com.portfolio.airlinebooking.airport.service.AirportService;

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
    // Tanpa @PreAuthorize: SecurityConfig sudah mewajibkan token, dan semua role boleh membaca.
    public AirportResponse getById(@PathVariable UUID id) {
        // id yang bukan UUID gagal dikonversi dan otomatis menjadi 400
        return service.getById(id);
    }
}