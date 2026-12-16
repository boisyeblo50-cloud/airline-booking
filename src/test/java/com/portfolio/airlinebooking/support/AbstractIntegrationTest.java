package com.portfolio.airlinebooking.support;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

// Induk semua integration test: aplikasi Spring penuh + PostgreSQL di container.
// Semua turunan memakai satu aplikasi dan satu container (context di-cache), jadi cepat.
@SpringBootTest
@Import(PostgresTestConfiguration.class)
public abstract class AbstractIntegrationTest {

    @DynamicPropertySource
    static void testProperties(DynamicPropertyRegistry registry) {
        // Kunci JWT acak khusus test: tidak ada secret nyata di kode
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String secret = Base64.getEncoder().encodeToString(key);
        registry.add("app.security.jwt.secret", () -> secret);
        // application.yml butuh nilai ini; koneksi sebenarnya tetap dari container
        registry.add("spring.datasource.password", () -> "diganti-testcontainers");
    }
}