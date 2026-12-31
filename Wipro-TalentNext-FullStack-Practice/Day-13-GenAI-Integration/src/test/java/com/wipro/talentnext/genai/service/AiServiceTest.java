package com.wipro.talentnext.genai.service;

import com.wipro.talentnext.genai.config.AiProperties;
import com.wipro.talentnext.genai.dto.ChatRequest;
import com.wipro.talentnext.genai.dto.ChatResponse;
import com.wipro.talentnext.genai.dto.ExplainRequest;
import com.wipro.talentnext.genai.dto.SummarizeRequest;
import com.wipro.talentnext.genai.provider.AiCompletion;
import com.wipro.talentnext.genai.provider.AiConfigurationMissingException;
import com.wipro.talentnext.genai.provider.AiMessage;
import com.wipro.talentnext.genai.provider.AiProviderClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private AiProviderClient providerClient;

    private AiProperties properties;
    private ChatHistoryService historyService;
    private AiService aiService;

    @BeforeEach
    void setUp() {
        properties = configuredProperties();
        historyService = new ChatHistoryService();
        aiService = new AiService(providerClient, properties, historyService);
    }

    @Test
    void chatUsesConversationIdAndAddsResponseToHistory() {
        stubProviderCompletion();
        ChatResponse response = aiService.chat(new ChatRequest("Explain Spring.", " convo-1 "));

        assertEquals("convo-1", response.conversationId());
        assertEquals("Generated answer.", response.response());
        assertEquals(List.of(response), aiService.getHistory());
    }

    @Test
    void summarizeBuildsDedicatedPromptAndKeepsSourceTextOutOfSystemMessage() {
        stubProviderCompletion();
        String text = "A long source document.";
        aiService.summarize(new SummarizeRequest(text));

        ArgumentCaptor<List<AiMessage>> captor = ArgumentCaptor.captor();
        verify(providerClient).complete(captor.capture());
        List<AiMessage> messages = captor.getValue();
        assertEquals("system", messages.get(0).role());
        assertTrue(messages.get(0).content().contains("Summarize"));
        assertEquals("user", messages.get(1).role());
        assertTrue(messages.get(1).content().contains(text));
        assertTrue(!messages.get(0).content().contains(text));
    }

    @Test
    void explainBuildsPlainLanguagePrompt() {
        stubProviderCompletion();
        aiService.explain(new ExplainRequest("Dependency injection"));

        ArgumentCaptor<List<AiMessage>> captor = ArgumentCaptor.captor();
        verify(providerClient).complete(captor.capture());
        assertTrue(captor.getValue().get(0).content().contains("plain language"));
        assertTrue(captor.getValue().get(1).content().contains("Dependency injection"));
    }

    @Test
    void missingConfigurationFailsBeforeCallingProvider() {
        properties.setApiKey("  ");

        assertThrows(AiConfigurationMissingException.class,
                () -> aiService.chat(new ChatRequest("Hello", null)));
        verify(providerClient, never()).complete(anyList());
        assertTrue(historyService.getRecent().isEmpty());
    }

    @Test
    void historyCanBeCleared() {
        stubProviderCompletion();
        aiService.chat(new ChatRequest("Hello", null));
        aiService.clearHistory();

        assertTrue(aiService.getHistory().isEmpty());
    }

    private AiProperties configuredProperties() {
        AiProperties configured = new AiProperties();
        configured.setApiKey("test-key");
        configured.setBaseUrl(URI.create("https://example.test/v1"));
        configured.setModel("test-model");
        configured.setTimeout(Duration.ofSeconds(2));
        return configured;
    }

    private void stubProviderCompletion() {
        when(providerClient.complete(anyList())).thenReturn(new AiCompletion("Generated answer.", "test-model"));
    }
}
