package com.wipro.talentnext.genai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.wipro.talentnext.genai.config.AiProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.concurrent.TimeoutException;

@Component
public class AiProviderClient {

    private final WebClient webClient;
    private final AiProperties properties;

    public AiProviderClient(WebClient aiWebClient, AiProperties properties) {
        this.webClient = aiWebClient;
        this.properties = properties;
    }

    public AiCompletion complete(List<AiMessage> messages) {
        if (!properties.isConfigured()) {
            throw new AiConfigurationMissingException(
                    "AI provider is not configured. Set the required AI environment variables and restart the service.");
        }

        JsonNode response;
        try {
            response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.path("/chat/completions").build())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(properties.getApiKey()))
                    .bodyValue(new ProviderRequest(properties.getModel(), messages))
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(properties.getTimeout());
        } catch (WebClientResponseException exception) {
            throw mapProviderResponse(exception);
        } catch (WebClientRequestException exception) {
            if (hasTimeoutCause(exception)) {
                throw new AiProviderException(HttpStatus.GATEWAY_TIMEOUT, "AI_PROVIDER_TIMEOUT",
                        "The AI provider request timed out.", exception);
            }
            throw new AiProviderException(HttpStatus.SERVICE_UNAVAILABLE, "AI_PROVIDER_UNAVAILABLE",
                    "Could not connect to the AI provider.", exception);
        } catch (WebClientException exception) {
            throw new AiProviderException(HttpStatus.BAD_GATEWAY, "AI_PROVIDER_INVALID_RESPONSE",
                    "The AI provider returned an unreadable response.", exception);
        } catch (IllegalStateException exception) {
            if (hasTimeoutCause(exception) || exception.getMessage() != null
                    && exception.getMessage().toLowerCase().contains("timeout")) {
                throw new AiProviderException(HttpStatus.GATEWAY_TIMEOUT, "AI_PROVIDER_TIMEOUT",
                        "The AI provider request timed out.", exception);
            }
            throw new AiProviderException(HttpStatus.BAD_GATEWAY, "AI_PROVIDER_INVALID_RESPONSE",
                    "The AI provider returned an unreadable response.", exception);
        }

        JsonNode content = response == null ? null : response.path("choices").path(0).path("message").path("content");
        if (content == null || !content.isTextual() || content.asText().isBlank()) {
            throw new AiProviderException(HttpStatus.BAD_GATEWAY, "AI_PROVIDER_INVALID_RESPONSE",
                    "The AI provider response did not contain generated text.");
        }
        return new AiCompletion(content.asText().trim(), properties.getModel());
    }

    private AiProviderException mapProviderResponse(WebClientResponseException exception) {
        int upstreamStatus = exception.getStatusCode().value();
        if (upstreamStatus == HttpStatus.UNAUTHORIZED.value() || upstreamStatus == HttpStatus.FORBIDDEN.value()) {
            return new AiProviderException(HttpStatus.BAD_GATEWAY, "AI_PROVIDER_AUTHENTICATION_FAILED",
                    "The AI provider rejected the configured credentials. Check AI_API_KEY.", exception);
        }
        if (upstreamStatus == HttpStatus.TOO_MANY_REQUESTS.value()) {
            return new AiProviderException(HttpStatus.TOO_MANY_REQUESTS, "AI_PROVIDER_RATE_LIMITED",
                    "The AI provider rate limit was reached. Try again later.", exception);
        }
        if (upstreamStatus == HttpStatus.REQUEST_TIMEOUT.value()
                || upstreamStatus == HttpStatus.GATEWAY_TIMEOUT.value()) {
            return new AiProviderException(HttpStatus.GATEWAY_TIMEOUT, "AI_PROVIDER_TIMEOUT",
                    "The AI provider request timed out.", exception);
        }
        return new AiProviderException(HttpStatus.BAD_GATEWAY, "AI_PROVIDER_ERROR",
                "The AI provider could not complete the request.", exception);
    }

    private boolean hasTimeoutCause(Throwable throwable) {
        Throwable cause = throwable;
        while (cause != null) {
            if (cause instanceof TimeoutException
                    || cause.getClass().getSimpleName().toLowerCase().contains("timeout")) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private record ProviderRequest(String model, List<AiMessage> messages) {
    }
}
