package com.example.secureemployeeapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record EmployeeRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,
        @NotBlank(message = "Department is required")
        @Size(max = 80, message = "Department cannot exceed 80 characters")
        String department,
        @NotNull(message = "Salary is required")
        @DecimalMin(value = "0.0", message = "Salary cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Salary can have at most 10 integer and 2 decimal digits")
        BigDecimal salary,
        @NotBlank(message = "Designation is required")
        @Size(max = 80, message = "Designation cannot exceed 80 characters")
        String designation) {
}
