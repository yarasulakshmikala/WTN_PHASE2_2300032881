package com.example.studentdatajpa.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,
        @NotBlank(message = "Department is required")
        @Size(max = 80, message = "Department must not exceed 80 characters")
        String department,
        @NotNull(message = "Marks are required")
        @DecimalMin(value = "0.0", message = "Marks must be at least 0")
        @DecimalMax(value = "100.0", message = "Marks must not exceed 100")
        @Digits(integer = 3, fraction = 2, message = "Marks must have at most 2 decimal places")
        BigDecimal marks) {
}
