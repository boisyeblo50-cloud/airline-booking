package com.portfolio.airlinebooking.common.security;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

// Jawaban untuk request yang ditolak Spring Security sebelum sampai ke controller.
// Dipasang di SecurityConfig, tanpa @Component, supaya mudah dipakai di test.
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override // 401: tidak ada token atau token tidak valid
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        write(response, 401, "Unauthorized", "Token tidak ada atau tidak valid");
    }

    @Override // 403: token sah, tetapi role tidak berhak
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        write(response, 403, "Forbidden", "Anda tidak memiliki akses ke sumber daya ini");
    }

    private void write(HttpServletResponse response, int status, String title,
                       String detail) throws IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        // Teks tetap, tanpa input pengguna, jadi aman dirangkai manual
        response.getWriter().write("{\"title\":\"" + title + "\",\"status\":" + status
                + ",\"detail\":\"" + detail + "\",\"timestamp\":\"" + Instant.now() + "\"}");
    }
}