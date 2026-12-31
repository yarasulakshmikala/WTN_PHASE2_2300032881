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
        HttpServer server = server(200,
                """
                {"id":5,"departmentName":"Engineering","departmentCode":"ENG","location":"Chennai"}
                """);
        try {
            var department = new DepartmentClient(WebClient.builder(),
                    "http://localhost:" + server.getAddress().getPort()).getDepartment(5L);
            assertEquals("Engineering", department.departmentName());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void translatesDepartmentNotFoundResponse() throws IOException {
        HttpServer server = server(404, "{}");
        try {
            DepartmentClient client = new DepartmentClient(WebClient.builder(),
                    "http://localhost:" + server.getAddress().getPort());
            assertThrows(DepartmentNotFoundException.class, () -> client.getDepartment(99L));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void translatesConnectionFailure() {
        DepartmentClient client = new DepartmentClient(WebClient.builder(), "http://localhost:1");
        assertThrows(DepartmentUnavailableException.class, () -> client.getDepartment(5L));
    }

    private HttpServer server(int status, String body) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/departments/5", exchange -> {
            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.createContext("/api/departments/99", exchange -> {
            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        return server;
    }
}
