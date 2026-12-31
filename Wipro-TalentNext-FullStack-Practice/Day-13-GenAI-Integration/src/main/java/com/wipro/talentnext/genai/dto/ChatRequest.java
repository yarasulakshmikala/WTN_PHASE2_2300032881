package com.wipro.talentnext.genai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "A prompt to send to the configured AI model.")
public record ChatRequest(
        @NotBlank
        @Size(max = 4_000)
        @Schema(example = "Explain how a Java HashMap handles collisions.")
        String prompt,

        @Size(max = 100)
        @Schema(example = "conversation-123")
        String conversationId
) {
}
