package com.example.secureemployeeapi.dto;

import com.example.secureemployeeapi.entity.UserRole;
import java.time.Instant;

public record UserResponse(Long id, String username, String email, UserRole role, Instant createdAt) {
}
