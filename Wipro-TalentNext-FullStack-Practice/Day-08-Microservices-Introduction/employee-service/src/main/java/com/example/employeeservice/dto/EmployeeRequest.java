package com.example.employeeservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotNull @jakarta.validation.constraints.Positive Long departmentId,
        @NotBlank @Size(max = 100) String designation,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal salary) {
}
