package com.portfolio.airlinebooking.airport.dto;

import com.portfolio.airlinebooking.airport.entity.AirportStatus;

// Parameter pencarian yang dikirim controller ke service.
public record AirportSearchCriteria(String q, AirportStatus status, String countryCode,
                                    int page, int size, String sortBy, String direction) { }