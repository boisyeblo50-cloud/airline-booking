package com.portfolio.airlinebooking.common.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OpenApiConfigTest {

    @Test // Unit test biasa: tanpa server dan database
    void hasCorrectTitleAndVersion() {
        var info = new OpenApiConfig().airlineOpenApi().getInfo();

        assertEquals("Airline Booking API", info.getTitle());
        assertEquals("v1", info.getVersion());
    }
}