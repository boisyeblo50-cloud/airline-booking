package com.portfolio.airlinebooking.common.exception;

// Dipakai semua domain ketika data yang diminta tidak ada (HTTP 404).
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}