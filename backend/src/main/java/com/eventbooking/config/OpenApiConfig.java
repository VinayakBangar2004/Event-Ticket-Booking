package com.eventbooking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI eventBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Event Ticket Booking API")
                        .version("v1")
                        .description("JWT-secured event discovery and ticket booking API. "
                                + "Sign in at /api/auth/login, then use the Authorize action for operations "
                                + "marked with bearerAuth. Validation and business errors use the ApiError schema."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the raw access token returned by /api/auth/login.")));
    }
}
