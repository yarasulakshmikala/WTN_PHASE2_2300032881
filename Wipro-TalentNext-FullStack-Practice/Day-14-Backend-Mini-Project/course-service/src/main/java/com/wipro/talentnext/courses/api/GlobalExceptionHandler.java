package com.wipro.talentnext.courses.api;

import com.wipro.talentnext.courses.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CourseNotFoundException.class)
    ResponseEntity<ApiError> notFound(RuntimeException ex, HttpServletRequest req) {
        return response(HttpStatus.NOT_FOUND, ex.getMessage(), req, Map.of());
    }
    @ExceptionHandler(RemoteStudentNotFoundException.class)
    ResponseEntity<ApiError> studentNotFound(RuntimeException ex, HttpServletRequest req) {
        return response(HttpStatus.BAD_REQUEST, ex.getMessage(), req, Map.of());
    }
    @ExceptionHandler({DuplicateCourseException.class, DuplicateEnrollmentException.class})
    ResponseEntity<ApiError> conflict(RuntimeException ex, HttpServletRequest req) {
        return response(HttpStatus.CONFLICT, ex.getMessage(), req, Map.of());
    }
    @ExceptionHandler(DownstreamServiceUnavailableException.class)
    ResponseEntity<ApiError> unavailable(RuntimeException ex, HttpServletRequest req) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req, Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var fields = ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(
                error -> error.getField(), error -> error.getDefaultMessage(), (a, b) -> a));
        return response(HttpStatus.BAD_REQUEST, "Request validation failed", req, fields);
    }
    private ResponseEntity<ApiError> response(HttpStatus status, String message, HttpServletRequest req,
                                              Map<String, String> fields) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI(), fields));
    }
}
