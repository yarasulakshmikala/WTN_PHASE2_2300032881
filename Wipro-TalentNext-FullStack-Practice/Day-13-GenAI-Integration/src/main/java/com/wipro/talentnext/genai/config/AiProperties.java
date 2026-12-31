package com.wipro.talentnext.genai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private String apiKey = "";
    private URI baseUrl = URI.create("https://api.openai.com/v1");
    private String model = "gpt-4o-mini";
    private Duration timeout = Duration.ofSeconds(30);

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public URI getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(URI baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public boolean isConfigured() {
        return missingSettings().isEmpty();
    }

    public List<String> missingSettings() {
        List<String> missing = new ArrayList<>();
        if (apiKey == null || apiKey.isBlank()) {
            missing.add("AI_API_KEY");
        }
        if (baseUrl == null || baseUrl.toString().isBlank()) {
            missing.add("AI_BASE_URL");
        }
        if (model == null || model.isBlank()) {
            missing.add("AI_MODEL");
        }
        return List.copyOf(missing);
    }
}
