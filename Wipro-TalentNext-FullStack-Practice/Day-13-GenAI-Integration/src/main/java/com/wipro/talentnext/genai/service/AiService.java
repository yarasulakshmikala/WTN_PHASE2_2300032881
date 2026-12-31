package com.wipro.talentnext.genai.service;

import com.wipro.talentnext.genai.config.AiProperties;
import com.wipro.talentnext.genai.dto.ChatRequest;
import com.wipro.talentnext.genai.dto.ChatResponse;
import com.wipro.talentnext.genai.dto.ConfigurationStatus;
import com.wipro.talentnext.genai.dto.ExplainRequest;
import com.wipro.talentnext.genai.dto.ServiceHealth;
import com.wipro.talentnext.genai.dto.SummarizeRequest;
import com.wipro.talentnext.genai.provider.AiCompletion;
import com.wipro.talentnext.genai.provider.AiConfigurationMissingException;
import com.wipro.talentnext.genai.provider.AiMessage;
import com.wipro.talentnext.genai.provider.AiProviderClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiService.class);

    private final AiProviderClient providerClient;
    private final AiProperties properties;
    private final ChatHistoryService historyService;

    public AiService(AiProviderClient providerClient, AiProperties properties, ChatHistoryService historyService) {
        this.providerClient = providerClient;
        this.properties = properties;
        this.historyService = historyService;
    }

    public ChatResponse chat(ChatRequest request) {
        String conversationId = request.conversationId() == null || request.conversationId().isBlank()
                ? UUID.randomUUID().toString()
                : request.conversationId().trim();
        return generate(request.prompt(), conversationId, PromptTemplates.generalChat(request.prompt()), "chat");
    }

    public ChatResponse summarize(SummarizeRequest request) {
        return generate(request.text(), UUID.randomUUID().toString(),
                PromptTemplates.summarize(request.text()), "summarize");
    }

    public ChatResponse explain(ExplainRequest request) {
        return generate(request.topic(), UUID.randomUUID().toString(),
                PromptTemplates.explain(request.topic()), "explain");
    }

    public ServiceHealth health() {
        return new ServiceHealth("UP", "genai-integration-service");
    }

    public ConfigurationStatus configurationStatus() {
        List<String> missingSettings = properties.missingSettings();
        return new ConfigurationStatus(
                missingSettings.isEmpty(),
                "OpenAI-compatible",
                properties.getModel(),
                missingSettings.isEmpty()
                        ? "AI provider configuration is available."
                        : "AI provider configuration is incomplete. Set the listed environment variables.",
                missingSettings
        );
    }

    public List<ChatResponse> getHistory() {
        return historyService.getRecent();
    }

    public void clearHistory() {
        historyService.clear();
    }

    private ChatResponse generate(String userInput, String conversationId, List<AiMessage> messages, String operation) {
        if (!properties.isConfigured()) {
            throw new AiConfigurationMissingException(
                    "AI provider is not configured. Set AI_API_KEY and verify AI_BASE_URL and AI_MODEL.");
        }

        AiCompletion completion = providerClient.complete(messages);
        ChatResponse response = new ChatResponse(
                conversationId,
                userInput,
                completion.content(),
                completion.model(),
                Instant.now()
        );
        historyService.add(response);
        LOGGER.info("AI operation={} conversationId={} model={} inputChars={} responseChars={}",
                operation, conversationId, completion.model(), userInput.length(), completion.content().length());
        return response;
    }
}
