package com.wipro.talentnext.genai.provider;

import com.wipro.talentnext.genai.config.AiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiProviderClientTest {

    private AiProperties properties;

    @BeforeEach
    void setUp() {
        properties = new AiProperties();
        properties.setApiKey("test-only-secret");
        properties.setBaseUrl(URI.create("https://provider.test/v1"));
        properties.setModel("test-model");
        properties.setTimeout(Duration.ofSeconds(2));
    }

    @Test
    void sendsOpenAiCompatibleRequestAndParsesCompletion() {
        AtomicReference<org.springframework.web.reactive.function.client.ClientRequest> captured = new AtomicReference<>();
        ExchangeFunction exchange = request -> {
            captured.set(request);
            return Mono.just(ClientResponse.create(HttpStatus.OK)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("""
                            {"choices":[{"message":{"content":"  Generated text.  "}}]}
                            """)
                    .build());
        };
        AiProviderClient client = new AiProviderClient(WebClient.builder()
                .baseUrl(properties.getBaseUrl().toString())
                .exchangeFunction(exchange)
                .build(), properties);

        AiCompletion completion = client.complete(List.of(new AiMessage("user", "Hello")));

        assertEquals("Generated text.", completion.content());
        assertEquals("test-model", completion.model());
        assertEquals("Bearer test-only-secret", captured.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
        assertEquals(URI.create("https://provider.test/v1/chat/completions"), captured.get().url());
    }

    @Test
    void rejectsMissingApiKeyWithoutMakingHttpRequest() {
        properties.setApiKey("");
        ExchangeFunction exchange = request -> {
            throw new AssertionError("Provider must not be called without configuration");
        };
        AiProviderClient client = new AiProviderClient(WebClient.builder().exchangeFunction(exchange).build(), properties);

        AiConfigurationMissingException exception = assertThrows(AiConfigurationMissingException.class,
                () -> client.complete(List.of(new AiMessage("user", "Hello"))));

        assertTrue(exception.getMessage().contains("not configured"));
    }

    @Test
    void mapsRateLimitAndUnauthorizedProviderResponses() {
        AiProviderException rateLimit = clientResponding(HttpStatus.TOO_MANY_REQUESTS, "{}");
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, rateLimit.getStatus());
        assertEquals("AI_PROVIDER_RATE_LIMITED", rateLimit.getCode());

        AiProviderException unauthorized = clientResponding(HttpStatus.UNAUTHORIZED, "{}");
        assertEquals(HttpStatus.BAD_GATEWAY, unauthorized.getStatus());
        assertEquals("AI_PROVIDER_AUTHENTICATION_FAILED", unauthorized.getCode());
        assertTrue(!unauthorized.getMessage().contains(properties.getApiKey()));

        AiProviderException upstreamFailure = clientResponding(HttpStatus.INTERNAL_SERVER_ERROR, "{}");
        assertEquals(HttpStatus.BAD_GATEWAY, upstreamFailure.getStatus());
        assertEquals("AI_PROVIDER_ERROR", upstreamFailure.getCode());
    }

    @Test
    void mapsProviderTimeoutAndConnectionFailure() {
        ExchangeFunction timeoutExchange = request -> Mono.error(new WebClientRequestException(
                new TimeoutException("provider timeout"), HttpMethod.POST, request.url(), request.headers()));
        AiProviderException timeout = assertThrows(AiProviderException.class,
                () -> client(timeoutExchange).complete(List.of(new AiMessage("user", "Hello"))));
        assertEquals(HttpStatus.GATEWAY_TIMEOUT, timeout.getStatus());

        ExchangeFunction connectionExchange = request -> Mono.error(new WebClientRequestException(
                new IOException("connection refused"), HttpMethod.POST, request.url(), request.headers()));
        AiProviderException unavailable = assertThrows(AiProviderException.class,
                () -> client(connectionExchange).complete(List.of(new AiMessage("user", "Hello"))));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, unavailable.getStatus());
    }

    @Test
    void rejectsUnexpectedSuccessfulResponseShape() {
        ExchangeFunction exchange = request -> Mono.just(ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body("{\"choices\":[]}")
                .build());

        AiProviderException exception = assertThrows(AiProviderException.class,
                () -> client(exchange).complete(List.of(new AiMessage("user", "Hello"))));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertEquals("AI_PROVIDER_INVALID_RESPONSE", exception.getCode());
    }

    private AiProviderException clientResponding(HttpStatus status, String body) {
        ExchangeFunction exchange = request -> Mono.just(ClientResponse.create(status)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .build());
        return assertThrows(AiProviderException.class,
                () -> client(exchange).complete(List.of(new AiMessage("user", "Hello"))));
    }

    private AiProviderClient client(ExchangeFunction exchange) {
        return new AiProviderClient(WebClient.builder()
                .baseUrl(properties.getBaseUrl().toString())
                .exchangeFunction(exchange)
                .build(), properties);
    }
}
