package com.example.secureemployeeapi.dto;

public record TokenResponse(String token, String tokenType, long expiresInSeconds) {
}
