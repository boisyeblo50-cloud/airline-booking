package com.portfolio.airlinebooking.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.portfolio.airlinebooking.auth.controller.AuthController;
import com.portfolio.airlinebooking.auth.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.portfolio.airlinebooking.auth.service.LoginService;
import com.portfolio.airlinebooking.auth.service.RefreshTokenService;

@WebMvcTest(AuthController.class) // Hanya lapisan web
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private RegistrationService service;
    @MockitoBean private RefreshTokenService refreshTokens; // dibutuhkan AuthController

    @Test
    void invalidInputReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"salah\",\"password\":\"123\",\"fullName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists())
                .andExpect(jsonPath("$.errors.fullName").exists());

    }
    @MockitoBean private LoginService loginService;

    @Test
    void emptyLoginReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}

