package com.example.employeeopenapi.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

@Schema(description = "Standard error returned when a request cannot be completed")
public record ApiError(
        @Schema(description = "Time the error occurred") Instant timestamp,
        @Schema(example = "400") int status,
        @Schema(example = "Bad Request") String error,
        @Schema(example = "Request validation failed") String message,
        @Schema(description = "Validation messages keyed by request field") Map<String, String> fieldErrors) {
}
