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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;

import com.portfolio.airlinebooking.common.exception.ResourceNotFoundException;
import com.portfolio.airlinebooking.airport.service.AirportService;
import com.portfolio.airlinebooking.airport.dto.UpdateAirportRequest;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import com.portfolio.airlinebooking.airport.dto.ChangeAirportStatusRequest;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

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
        when(service.getById(any(UUID.class), anyBoolean()))
                .thenThrow(new ResourceNotFoundException("Bandara tidak ditemukan"));

        mockMvc.perform(get("/api/v1/airports/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Bandara tidak ditemukan"));
    }

    @Test
    void listReturnsPageStructure() throws Exception {
        when(service.search(any(AirportSearchCriteria.class), anyBoolean()))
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

    @Test // semua kesalahan sekaligus, termasuk version yang wajib
    void updateWithInvalidBodyReturns400() throws Exception {
        String body = "{\"name\":\"\",\"city\":\"Sorong\",\"countryCode\":\"IDN\",\"timeZone\":\"WIT\"}";

        mockMvc.perform(put("/api/v1/airports/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.countryCode").exists())
                .andExpect(jsonPath("$.errors.timeZone").exists())
                .andExpect(jsonPath("$.errors.version").exists());
    }

    @Test
    void updateUnknownAirportReturns404() throws Exception {
        when(service.update(any(UUID.class), any(UpdateAirportRequest.class)))
                .thenThrow(new ResourceNotFoundException("Bandara tidak ditemukan"));
        String body = "{\"name\":\"X\",\"city\":\"Y\",\"countryCode\":\"ID\","
                + "\"timeZone\":\"Asia/Jayapura\",\"version\":0}";

        mockMvc.perform(put("/api/v1/airports/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }
    @Test // nilai status di luar ACTIVE dan INACTIVE
    void patchStatusWithInvalidValueReturns400() throws Exception {
        mockMvc.perform(patch("/api/v1/airports/" + UUID.randomUUID() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BOS\",\"version\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test // status dan version wajib diisi
    void patchStatusWithMissingFieldsReturns400() throws Exception {
        mockMvc.perform(patch("/api/v1/airports/" + UUID.randomUUID() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").exists())
                .andExpect(jsonPath("$.errors.version").exists());
    }

    @Test
    void patchStatusUnknownAirportReturns404() throws Exception {
        when(service.changeStatus(any(UUID.class), any(ChangeAirportStatusRequest.class)))
                .thenThrow(new ResourceNotFoundException("Bandara tidak ditemukan"));

        mockMvc.perform(patch("/api/v1/airports/" + UUID.randomUUID() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INACTIVE\",\"version\":0}"))
                .andExpect(status().isNotFound());
    }

    @Test // slice WebMvcTest tanpa identitas: pandangan paling terbatas
    void listWithoutAuthenticationUsesRestrictedView() throws Exception {
        when(service.search(any(AirportSearchCriteria.class), anyBoolean()))
                .thenReturn(new PageResponse<AirportResponse>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/v1/airports")).andExpect(status().isOk());

        verify(service).search(any(AirportSearchCriteria.class), eq(false));
    }

    @Test // peran pengelola: pandangan penuh
    void listForManagerUsesFullView() throws Exception {
        when(service.search(any(AirportSearchCriteria.class), anyBoolean()))
                .thenReturn(new PageResponse<AirportResponse>(List.of(), 0, 20, 0, 0));
        var admin = new UsernamePasswordAuthenticationToken("admin", "n/a",
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));

        mockMvc.perform(get("/api/v1/airports").principal(admin)).andExpect(status().isOk());

        verify(service).search(any(AirportSearchCriteria.class), eq(true));
    }
}