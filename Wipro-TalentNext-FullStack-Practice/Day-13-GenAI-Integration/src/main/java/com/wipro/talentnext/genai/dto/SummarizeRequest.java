package com.wipro.talentnext.genai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Text to summarize.")
public record SummarizeRequest(
        @NotBlank
        @Size(max = 20_000)
        @Schema(example = "Spring Boot auto-configuration configures application components based on the classpath and settings.")
        String text
) {
}
