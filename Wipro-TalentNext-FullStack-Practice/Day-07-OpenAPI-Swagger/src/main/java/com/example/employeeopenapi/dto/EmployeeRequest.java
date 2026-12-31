package com.example.employeeopenapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "Employee fields supplied when creating or replacing an employee")
public record EmployeeRequest(
        @Schema(description = "Employee's full name", example = "Asha Rao", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name,
        @Schema(description = "Unique contact email", example = "asha@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,
        @Schema(description = "Employee's department", example = "Engineering", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Department is required")
        @Size(max = 80, message = "Department cannot exceed 80 characters")
        String department,
        @Schema(description = "Job title", example = "Software Engineer", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Designation is required")
        @Size(max = 80, message = "Designation cannot exceed 80 characters")
        String designation,
        @Schema(description = "Annual salary in currency units, greater than zero", example = "92000.00",
                minimum = "0", exclusiveMinimum = true, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Salary is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive")
        @Digits(integer = 10, fraction = 2, message = "Salary can have at most 10 integer and 2 decimal digits")
        BigDecimal salary) {
}
