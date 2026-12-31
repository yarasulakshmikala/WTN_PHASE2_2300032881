package com.agriconnect.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI agriConnectOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgriConnect — Agriculture Marketplace API")
                        .description("Direct Farmer-to-Buyer Online Trading System REST API. "
                                + "Note: Market price seed records are SAMPLE_DEMO data, online payments use a "
                                + "clearly labeled SIMULATED workflow, and delivery tracking uses mock logistics.")
                        .version("1.0.0")
                        .contact(new Contact().name("AgriConnect Team").email("support@agriconnect.local")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
