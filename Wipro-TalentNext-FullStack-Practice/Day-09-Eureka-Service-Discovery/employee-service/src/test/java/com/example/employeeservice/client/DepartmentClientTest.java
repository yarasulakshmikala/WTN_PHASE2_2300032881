package com.example.employeeservice.client;

import com.example.employeeservice.exception.DepartmentNotFoundException;
import com.example.employeeservice.exception.DepartmentUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DepartmentClientTest {
    @Test
    void readsDepartmentFromHttpResponse() throws IOException {
        HttpServer server = createServer(200,
                """
                {"id":4,"name":"Engineering","description":"Builds products"}
                """);
        try {
            var response = new DepartmentClient(WebClient.builder(),
                    "localhost:" + server.getAddress().getPort()).getDepartment(4L);
            assertEquals("Engineering", response.name());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void mapsDepartmentNotFoundToDomainException() throws IOException {
        HttpServer server = createServer(404, "{}");
        try {
            DepartmentClient client = new DepartmentClient(WebClient.builder(),
                    "localhost:" + server.getAddress().getPort());
            assertThrows(DepartmentNotFoundException.class, () -> client.getDepartment(99L));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void mapsConnectionFailureToServiceUnavailableException() {
        DepartmentClient client = new DepartmentClient(WebClient.builder(), "localhost:1");
        assertThrows(DepartmentUnavailableException.class, () -> client.getDepartment(4L));
    }

    private HttpServer createServer(int status, String body) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/departments/4", exchange -> {
            byte[] content = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, content.length);
            exchange.getResponseBody().write(content);
            exchange.close();
        });
        server.createContext("/api/departments/99", exchange -> {
            byte[] content = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, content.length);
            exchange.getResponseBody().write(content);
            exchange.close();
        });
        server.start();
        return server;
    }
}
