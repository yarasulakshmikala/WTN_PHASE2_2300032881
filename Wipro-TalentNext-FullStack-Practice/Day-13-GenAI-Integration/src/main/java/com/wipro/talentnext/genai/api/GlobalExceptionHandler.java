package com.wipro.talentnext.genai.api;

import com.wipro.talentnext.genai.dto.ApiErrorResponse;
import com.wipro.talentnext.genai.provider.AiConfigurationMissingException;
import com.wipro.talentnext.genai.provider.AiProviderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "Request validation failed.", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody() {
        return response(HttpStatus.BAD_REQUEST, "INVALID_JSON",
                "Request body must contain valid JSON.", Map.of());
    }

    @ExceptionHandler(AiConfigurationMissingException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingConfiguration(AiConfigurationMissingException exception) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "AI_CONFIGURATION_MISSING",
                exception.getMessage(), Map.of());
    }

    @ExceptionHandler(AiProviderException.class)
    public ResponseEntity<ApiErrorResponse> handleProviderError(AiProviderException exception) {
        if (exception.getStatus().is5xxServerError()) {
            LOGGER.warn("AI provider operation failed with code={}", exception.getCode());
        }
        return response(exception.getStatus(), exception.getCode(), exception.getMessage(), Map.of());
    }

    private ResponseEntity<ApiErrorResponse> response(
            HttpStatus status,
            String code,
            String message,
            Map<String, String> validationErrors
    ) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                code,
                message,
                validationErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}
