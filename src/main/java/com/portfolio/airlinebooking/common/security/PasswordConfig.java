package com.portfolio.airlinebooking.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {
    @Bean // BCrypt: hash satu arah dengan salt, sengaja lambat
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}