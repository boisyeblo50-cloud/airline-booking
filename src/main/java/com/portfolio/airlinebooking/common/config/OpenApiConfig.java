package com.portfolio.airlinebooking.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // Class berisi pengaturan, dibaca Spring saat startup
public class OpenApiConfig {

    @Bean // Objek ini dikelola Spring dan dipakai springdoc
    public OpenAPI airlineOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Airline Booking API")
                .version("v1") // Versi kontrak API, bukan versi aplikasi
                .description("Simulasi reservasi tiket pesawat untuk portofolio"));
    }
}