package com.example.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
class GatewayApplicationTest {
    @Autowired
    private RouteLocator routeLocator;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private Environment environment;

    @Test
    void applicationContextAndHealthEndpointAreAvailable() {
        assertEquals("api-gateway", environment.getProperty("spring.application.name"));
        WebTestClient.bindToApplicationContext(applicationContext)
                .build()
                .get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void explicitRoutesUseEurekaServiceIdsAndPreserveApiPaths() {
        Map<String, Route> routes = routeLocator.getRoutes()
                .collectList()
                .block()
                .stream()
                .collect(Collectors.toMap(Route::getId, Function.identity()));

        assertEquals("lb://department-service", routes.get("department-service").getUri().toString());
        assertEquals("lb://employee-service", routes.get("employee-service").getUri().toString());
        assertTrue(matches(routes.get("department-service"), "/api/departments"));
        assertTrue(matches(routes.get("department-service"), "/api/departments/10"));
        assertTrue(matches(routes.get("employee-service"), "/api/employees"));
        assertTrue(matches(routes.get("employee-service"), "/api/employees/department/10"));
        assertFalse(matches(routes.get("department-service"), "/api/employees/10"));
    }

    @Test
    void gatewayIsConfiguredAsEurekaClientNotRegistryServer() {
        assertEquals("true", environment.getProperty("eureka.client.register-with-eureka"));
        assertEquals("true", environment.getProperty("eureka.client.fetch-registry"));
        assertEquals("http://localhost:8761/eureka/",
                environment.getProperty("eureka.client.service-url.defaultZone"));
    }

    private boolean matches(Route route, String path) {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get(path).build());
        return Boolean.TRUE.equals(Mono.from(route.getPredicate().apply(exchange)).block());
    }
}
