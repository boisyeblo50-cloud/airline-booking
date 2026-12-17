package com.portfolio.airlinebooking.airline.entity;

// Harus sama dengan CHECK constraint ck_airlines_status di migration.
public enum AirlineStatus {
    ACTIVE,   // beroperasi dan bisa dipakai penerbangan
    INACTIVE  // disembunyikan tanpa menghapus riwayat
}