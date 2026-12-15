package com.portfolio.airlinebooking.common.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

// Menampung app.security.jwt dari application.yml
@ConfigurationProperties("app.security.jwt")
public record JwtProperties(String secret, Duration ttl) { }