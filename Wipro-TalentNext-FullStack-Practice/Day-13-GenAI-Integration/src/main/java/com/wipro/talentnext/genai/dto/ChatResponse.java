package com.wipro.talentnext.genai.dto;

import java.time.Instant;

public record ChatResponse(
        String conversationId,
        String prompt,
        String response,
        String model,
        Instant timestamp
) {
}
