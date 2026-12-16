package com.portfolio.airlinebooking.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Menyalakan PostgreSQL sungguhan di Docker khusus untuk test.
@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestConfiguration {

    @Bean
    @ServiceConnection // URL, username, dan password otomatis dipakai aplikasi
    PostgreSQLContainer postgres() {
        // Samakan dengan versi PostgreSQL di lingkungan nyata (lokal Anda: 18)
        return new PostgreSQLContainer("postgres:18-alpine");
    }
}