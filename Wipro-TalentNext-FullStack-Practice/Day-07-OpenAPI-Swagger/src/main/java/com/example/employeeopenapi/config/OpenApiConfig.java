package com.example.employeeopenapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Employee Management REST API",
                description = "Documented employee CRUD, search, pagination, sorting, and validation examples.",
                version = "1.0.0",
                contact = @Contact(name = "API Maintainer", email = "api-maintainer@example.org"),
                license = @License(name = "Educational Use")),
        servers = @Server(url = "http://localhost:8087", description = "Local development server"))
public class OpenApiConfig {
}
