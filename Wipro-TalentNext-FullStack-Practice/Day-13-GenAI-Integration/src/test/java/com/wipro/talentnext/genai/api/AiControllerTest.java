package com.wipro.talentnext.genai.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.talentnext.genai.dto.ChatRequest;
import com.wipro.talentnext.genai.dto.ChatResponse;
import com.wipro.talentnext.genai.dto.ConfigurationStatus;
import com.wipro.talentnext.genai.dto.ServiceHealth;
import com.wipro.talentnext.genai.service.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AiService aiService;

    @Test
    void chatEndpointReturnsChatResponse() throws Exception {
        ChatResponse response = sampleResponse();
        when(aiService.chat(any(ChatRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new ChatRequest("Explain Spring.", "conversation-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("conversation-1"))
                .andExpect(jsonPath("$.response").value("A simple explanation."));
    }

    @Test
    void validatesChatSummarizeAndExplainRequests() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prompt\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.prompt").exists());
        mockMvc.perform(post("/api/ai/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.text").exists());
        mockMvc.perform(post("/api/ai/explain")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.topic").exists());
    }

    @Test
    void summarizeAndExplainEndpointsReturnResponses() throws Exception {
        when(aiService.summarize(any())).thenReturn(sampleResponse());
        when(aiService.explain(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/ai/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Some source text.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("test-model"));
        mockMvc.perform(post("/api/ai/explain")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\"Dependency injection\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").exists());
    }

    @Test
    void healthAndConfigStatusDoNotExposeSecretValues() throws Exception {
        when(aiService.health()).thenReturn(new ServiceHealth("UP", "genai-integration-service"));
        when(aiService.configurationStatus()).thenReturn(new ConfigurationStatus(
                false, "OpenAI-compatible", "test-model", "AI configuration is incomplete.", List.of("AI_API_KEY")));

        mockMvc.perform(get("/api/ai/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/api/ai/config-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(false))
                .andExpect(jsonPath("$.missingSettings[0]").value("AI_API_KEY"))
                .andExpect(jsonPath("$.apiKey").doesNotExist());
    }

    @Test
    void readsAndClearsHistory() throws Exception {
        when(aiService.getHistory()).thenReturn(List.of(sampleResponse()));
        doNothing().when(aiService).clearHistory();

        mockMvc.perform(get("/api/ai/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].prompt").value("Explain Spring."));
        mockMvc.perform(delete("/api/ai/history"))
                .andExpect(status().isNoContent());
        verify(aiService).clearHistory();
    }

    private ChatResponse sampleResponse() {
        return new ChatResponse("conversation-1", "Explain Spring.", "A simple explanation.",
                "test-model", Instant.parse("2026-01-01T10:00:00Z"));
    }
}
