package com.portfolio.airlinebooking.airline.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.portfolio.airlinebooking.airline.dto.AirlineResponse;
import com.portfolio.airlinebooking.airline.dto.CreateAirlineRequest;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;
import com.portfolio.airlinebooking.airline.service.AirlineService;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import java.util.List;
import com.portfolio.airlinebooking.airline.dto.AirlineSearchCriteria;
import com.portfolio.airlinebooking.common.dto.PageResponse;

@WebMvcTest(AirlineController.class)
class AirlineControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AirlineService service;

    @Test // tiga field salah sekaligus: tiap field mendapat pesan sendiri
    void invalidInputReturns400WithFieldErrors() throws Exception {
        String body = "{\"iataCode\":\"G\",\"icaoCode\":\"GI\",\"name\":\"\",\"countryCode\":\"IDN\"}";

        mockMvc.perform(post("/api/v1/airlines")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.iataCode").exists())
                .andExpect(jsonPath("$.errors.icaoCode").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.countryCode").exists());
    }

    @Test // input valid: 201 dan header Location
    void validInputReturns201WithLocation() throws Exception {
        when(service.create(any(CreateAirlineRequest.class))).thenReturn(new AirlineResponse(
                UUID.randomUUID(), "GA", "GIA", "Garuda Indonesia", "ID",
                AirlineStatus.ACTIVE, Instant.now(), Instant.now(), 0L));
        String body = "{\"iataCode\":\"GA\",\"icaoCode\":\"GIA\","
                + "\"name\":\"Garuda Indonesia\",\"countryCode\":\"ID\"}";

        mockMvc.perform(post("/api/v1/airlines")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.iataCode").value("GA"));
    }

    // ---------- GET /{id} ----------

    private AirlineResponse sampleResponse() {
        return new AirlineResponse(UUID.randomUUID(), "GA", "GIA", "Garuda Indonesia", "ID",
                AirlineStatus.ACTIVE, Instant.now(), Instant.now(), 0L);
    }

    @Test
    void nonUuidIdReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/airlines/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'id' tidak valid"));
    }

    @Test
    void unknownAirlineReturns404() throws Exception {
        when(service.getById(any(UUID.class), anyBoolean()))
                .thenThrow(new ResourceNotFoundException("Maskapai tidak ditemukan"));

        mockMvc.perform(get("/api/v1/airlines/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Maskapai tidak ditemukan"));
    }

    @Test // slice WebMvcTest tanpa identitas: pandangan paling terbatas
    void getWithoutAuthenticationUsesRestrictedView() throws Exception {
        when(service.getById(any(UUID.class), anyBoolean())).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/airlines/" + UUID.randomUUID())).andExpect(status().isOk());

        verify(service).getById(any(UUID.class), eq(false));
    }

    @Test // peran pengelola: pandangan penuh
    void getForManagerUsesFullView() throws Exception {
        when(service.getById(any(UUID.class), anyBoolean())).thenReturn(sampleResponse());
        var admin = new UsernamePasswordAuthenticationToken("admin", "n/a",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));

        mockMvc.perform(get("/api/v1/airlines/" + UUID.randomUUID()).principal(admin))
                .andExpect(status().isOk());

        verify(service).getById(any(UUID.class), eq(true));
    }

    // ---------- GET (daftar) ----------

    @Test
    void listReturnsPageStructure() throws Exception {
        when(service.search(any(AirlineSearchCriteria.class), anyBoolean()))
                .thenReturn(new PageResponse<AirlineResponse>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/airlines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test // nilai "abc" tidak boleh dipantulkan
    void invalidSizeReturnsGenericMessage() throws Exception {
        mockMvc.perform(get("/api/v1/airlines").param("size", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parameter 'size' tidak valid"));
    }

    @Test // slice WebMvcTest tanpa identitas: pandangan paling terbatas
    void listWithoutAuthenticationUsesRestrictedView() throws Exception {
        when(service.search(any(AirlineSearchCriteria.class), anyBoolean()))
                .thenReturn(new PageResponse<AirlineResponse>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/airlines")).andExpect(status().isOk());

        verify(service).search(any(AirlineSearchCriteria.class), eq(false));
    }

    @Test // peran pengelola: pandangan penuh
    void listForManagerUsesFullView() throws Exception {
        when(service.search(any(AirlineSearchCriteria.class), anyBoolean()))
                .thenReturn(new PageResponse<AirlineResponse>(List.of(), 0, 20, 0, 0));
        var admin = new UsernamePasswordAuthenticationToken("admin", "n/a",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));

        mockMvc.perform(get("/api/v1/airlines").principal(admin)).andExpect(status().isOk());

        verify(service).search(any(AirlineSearchCriteria.class), eq(true));
    }
}