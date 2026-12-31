package com.wipro.talentnext.genai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "ai.api-key=",
        "ai.base-url=https://provider.invalid/v1",
        "ai.model=test-model"
})
class GenAiApplicationStartupTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void startsWithoutApiKeyAndReportsConfigurationStatusWithoutSecret() {
        ResponseEntity<String> statusResponse = restTemplate.getForEntity("/api/ai/config-status", String.class);

        assertEquals(200, statusResponse.getStatusCode().value());
        assertTrue(statusResponse.getBody().contains("\"configured\":false"));
        assertTrue(statusResponse.getBody().contains("\"AI_API_KEY\""));
        assertFalse(statusResponse.getBody().contains("test-only-secret"));
        assertFalse(statusResponse.getBody().contains("\"apiKey\""));
    }

    @Test
    void healthIsAvailableWithoutAnApiKey() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/ai/health", String.class);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().contains("\"status\":\"UP\""));
    }
}
