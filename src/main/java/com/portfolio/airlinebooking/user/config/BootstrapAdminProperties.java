package com.portfolio.airlinebooking.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Menampung app.bootstrap.admin dari application.yml
@ConfigurationProperties("app.bootstrap.admin")
public record BootstrapAdminProperties(String email, String password, String fullName) {

    @Override // Password tidak boleh muncul di log
    public String toString() {
        return "BootstrapAdminProperties[protected]";
    }
}