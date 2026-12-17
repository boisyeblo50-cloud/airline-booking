package com.portfolio.airlinebooking.airline.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "airlines")
public class Airline {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "iata_code", nullable = false, length = 2)
    private String iataCode;

    @Column(name = "icao_code", length = 3)
    private String icaoCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Enumerated(EnumType.STRING) // simpan nama, bukan angka urutan
    @Column(nullable = false, length = 20)
    private AirlineStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version // optimistic locking: dua update bersamaan tidak saling menimpa
    private Long version;

    protected Airline() { } // dibutuhkan JPA

    public Airline(String iataCode, String icaoCode, String name, String countryCode,
                   AirlineStatus status) {
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.name = name;
        this.countryCode = countryCode;
        this.status = status;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate // dipanggil JPA setiap kali baris benar-benar diubah
    void touch() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getIataCode() { return iataCode; }
    public String getIcaoCode() { return icaoCode; }
    public String getName() { return name; }
    public String getCountryCode() { return countryCode; }
    public AirlineStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}