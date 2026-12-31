package com.example.studentrestadvanced.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentRestOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Student REST Advanced API")
                .version("1.0.0")
                .description("REST API for managing student records, including paging, sorting, search, and filters."));
    }
}
