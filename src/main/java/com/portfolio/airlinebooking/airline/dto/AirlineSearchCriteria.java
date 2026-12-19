package com.portfolio.airlinebooking.airline.dto;

import com.portfolio.airlinebooking.airline.entity.AirlineStatus;

// Parameter pencarian yang dikirim controller ke service.
public record AirlineSearchCriteria(String q, AirlineStatus status, String countryCode,
                                    int page, int size, String sortBy, String direction) { }