package com.wipro.talentnext.genai.dto;

import java.util.List;

public record ConfigurationStatus(
        boolean configured,
        String provider,
        String model,
        String message,
        List<String> missingSettings
) {
}
