package com.portfolio.airlinebooking.airport.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "airports")
public class Airport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "iata_code", nullable = false, length = 3)
    private String iataCode;

    @Column(name = "icao_code", length = 4)
    private String icaoCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "time_zone", nullable = false, length = 64)
    private String timeZone;

    @Enumerated(EnumType.STRING) // simpan nama, bukan angka urutan
    @Column(nullable = false, length = 20)
    private AirportStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version // optimistic locking: dua update bersamaan tidak saling menimpa
    private Long version;

    protected Airport() { } // dibutuhkan JPA

    public Airport(String iataCode, String icaoCode, String name, String city,
                   String countryCode, String timeZone, AirportStatus status) {
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.name = name;
        this.city = city;
        this.countryCode = countryCode;
        this.timeZone = timeZone;
        this.status = status;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate // dipanggil JPA setiap kali baris diubah
    void touch() {
        this.updatedAt = Instant.now();
    }

    // Mengubah data yang boleh diubah. iataCode dan status sengaja tidak termasuk.
    public void update(String icaoCode, String name, String city, String countryCode, String timeZone) {
        this.icaoCode = icaoCode;
        this.name = name;
        this.city = city;
        this.countryCode = countryCode;
        this.timeZone = timeZone;
    }

    // Mengubah status saja. Data lain tidak tersentuh.
    public void changeStatus(AirportStatus newStatus) {
        this.status = newStatus;
    }

    public UUID getId() { return id; }
    public String getIataCode() { return iataCode; }
    public String getIcaoCode() { return icaoCode; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getCountryCode() { return countryCode; }
    public String getTimeZone() { return timeZone; }
    public AirportStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}