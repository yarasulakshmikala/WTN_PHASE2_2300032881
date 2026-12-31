package com.wipro.talentnext.genai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "A technical topic to explain in simple terms.")
public record ExplainRequest(
        @NotBlank
        @Size(max = 2_000)
        @Schema(example = "Dependency injection in Spring")
        String topic
) {
}
