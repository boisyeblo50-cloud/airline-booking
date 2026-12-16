package com.portfolio.airlinebooking.airport.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.airlinebooking.airport.dto.AirportResponse;
import com.portfolio.airlinebooking.airport.dto.AirportSearchCriteria;
import com.portfolio.airlinebooking.common.dto.PageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import com.portfolio.airlinebooking.airport.service.AirportService;

import java.util.List;
import java.util.UUID;

@WebMvcTest(AirportController.class)
class AirportControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AirportService service;

    @Test // empat field salah sekaligus: tiap field mendapat pesan sendiri
    void invalidInputReturns400WithFieldErrors() throws Exception {
        String body = "{\"iataCode\":\"SO\",\"name\":\"\",\"city\":\"Sorong\","
                + "\"countryCode\":\"IDN\",\"timeZone\":\"WIT\"}";

        mockMvc.perform(post("/api/v1/airports")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.iataCode").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.countryCode").exists())
                .andExpect(jsonPath("$.errors.timeZone").exists());
    }

    @Test // id bukan UUID
    void nonUuidIdReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/airports/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test // service melempar not found
    void unknownAirportReturns404() throws Exception {
        when(service.getById(any(UUID.class)))
                .thenThrow(new ResourceNotFoundException("Bandara tidak ditemukan"));

        mockMvc.perform(get("/api/v1/airports/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Bandara tidak ditemukan"));
    }

    @Test
    void listReturnsPageStructure() throws Exception {
        when(service.search(any(AirportSearchCriteria.class)))
                .thenReturn(new PageResponse<AirportResponse>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/airports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test // nilai "abc" tidak boleh dipantulkan
    void invalidSizeReturnsGenericMessage() throws Exception {
        mockMvc.perform(get("/api/v1/airports").param("size", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'size' tidak valid"));
    }
}