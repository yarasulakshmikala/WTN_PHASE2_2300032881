package com.wipro.talentnext.genai.api;

import com.wipro.talentnext.genai.dto.ChatRequest;
import com.wipro.talentnext.genai.dto.ChatResponse;
import com.wipro.talentnext.genai.dto.ConfigurationStatus;
import com.wipro.talentnext.genai.dto.ExplainRequest;
import com.wipro.talentnext.genai.dto.ServiceHealth;
import com.wipro.talentnext.genai.dto.SummarizeRequest;
import com.wipro.talentnext.genai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "Generative AI", description = "Prompt an OpenAI-compatible chat completion provider.")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Chat with the AI model", description = "Sends a general prompt and optional conversation ID to the configured provider.")
    @ApiResponse(responseCode = "200", description = "Generated response",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "Chat response", value = """
                            {"conversationId":"conversation-123","prompt":"Explain dependency injection.","response":"Dependency injection supplies an object with the dependencies it needs.","model":"gpt-4o-mini","timestamp":"2026-12-31T04:30:00Z"}
                            """)))
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return aiService.chat(request);
    }

    @PostMapping("/summarize")
    @Operation(summary = "Summarize text", description = "Uses a dedicated summarization system prompt and returns the generated summary.")
    @ApiResponse(responseCode = "200", description = "Generated summary",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "Summary response", value = """
                            {"conversationId":"generated-uuid","prompt":"Spring Boot configures components based on classpath and settings.","response":"Spring Boot automatically configures components using the classpath and application settings.","model":"gpt-4o-mini","timestamp":"2026-12-31T04:30:00Z"}
                            """)))
    public ChatResponse summarize(@Valid @RequestBody SummarizeRequest request) {
        return aiService.summarize(request);
    }

    @PostMapping("/explain")
    @Operation(summary = "Explain a technical topic", description = "Requests a beginner-friendly explanation with an example.")
    @ApiResponse(responseCode = "200", description = "Generated explanation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "Explanation response", value = """
                            {"conversationId":"generated-uuid","prompt":"Dependency injection in Spring","response":"Dependency injection is when Spring supplies a class with the objects it needs. For example, Spring can pass a repository into a service.","model":"gpt-4o-mini","timestamp":"2026-12-31T04:30:00Z"}
                            """)))
    public ChatResponse explain(@Valid @RequestBody ExplainRequest request) {
        return aiService.explain(request);
    }

    @GetMapping("/health")
    @Operation(summary = "Application health")
    @ApiResponse(responseCode = "200", description = "Service liveness",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(value = "{\"status\":\"UP\",\"service\":\"genai-integration-service\"}")))
    public ServiceHealth health() {
        return aiService.health();
    }

    @GetMapping("/config-status")
    @Operation(summary = "AI provider configuration status", description = "Reports configuration availability without returning the API key.")
    @ApiResponse(responseCode = "200", description = "Configuration status; secret values are never included",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(value = "{\"configured\":false,\"provider\":\"OpenAI-compatible\",\"model\":\"gpt-4o-mini\",\"message\":\"AI provider configuration is incomplete. Set the listed environment variables.\",\"missingSettings\":[\"AI_API_KEY\"]}")))
    public ConfigurationStatus configurationStatus() {
        return aiService.configurationStatus();
    }

    @GetMapping("/history")
    @Operation(summary = "Get recent chat history", description = "Returns up to 500 most recent successful prompts and responses for this process.")
    @ApiResponse(responseCode = "200", description = "Recent AI responses",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(value = "[{\"conversationId\":\"conversation-123\",\"prompt\":\"Hello\",\"response\":\"Hello! How can I help?\",\"model\":\"gpt-4o-mini\",\"timestamp\":\"2026-12-31T04:30:00Z\"}]")))
    public List<ChatResponse> getHistory() {
        return aiService.getHistory();
    }

    @DeleteMapping("/history")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Clear chat history", description = "Deletes all in-memory history entries for this process.")
    @ApiResponse(responseCode = "204", description = "History cleared")
    public void clearHistory() {
        aiService.clearHistory();
    }
}
