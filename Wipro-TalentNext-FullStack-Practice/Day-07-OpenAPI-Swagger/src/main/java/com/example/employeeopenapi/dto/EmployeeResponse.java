package com.example.employeeopenapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Employee details returned by the API")
public record EmployeeResponse(
        @Schema(description = "Database-generated employee ID", example = "17") Long id,
        @Schema(description = "Employee's full name", example = "Asha Rao") String name,
        @Schema(description = "Contact email", example = "asha@example.com") String email,
        @Schema(description = "Department", example = "Engineering") String department,
        @Schema(description = "Job title", example = "Software Engineer") String designation,
        @Schema(description = "Annual salary", example = "92000.00") BigDecimal salary) {
}
