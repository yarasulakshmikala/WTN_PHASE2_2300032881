package com.example.employeeservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI employeeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Employee Service API")
                .description("Employee data API with department resolution through Eureka service discovery.")
                .version("1.0.0"));
    }
}
