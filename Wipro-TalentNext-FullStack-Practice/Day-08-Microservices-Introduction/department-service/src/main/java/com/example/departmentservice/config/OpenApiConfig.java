package com.example.departmentservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI departmentOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Department Service API")
                .description("REST API for independently managing department data.")
                .version("1.0.0"));
    }
}
