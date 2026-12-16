package com.portfolio.airlinebooking.airport.entity;

// Harus sama dengan CHECK constraint ck_airports_status di migration.
public enum AirportStatus {
    ACTIVE,   // dipakai untuk penerbangan
    INACTIVE  // disembunyikan tanpa menghapus riwayat
}