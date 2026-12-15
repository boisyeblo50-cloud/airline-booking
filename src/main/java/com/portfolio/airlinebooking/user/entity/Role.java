package com.portfolio.airlinebooking.user.entity;

// Daftar role, harus sama dengan CHECK constraint di migration
public enum Role {
    SUPER_ADMIN, ADMIN, FLIGHT_MANAGER, BOOKING_STAFF, FINANCE_ADMIN, CUSTOMER
}