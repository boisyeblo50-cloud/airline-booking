package com.portfolio.airlinebooking.common.exception;

// Dipakai semua domain untuk data yang bentrok (HTTP 409)
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}