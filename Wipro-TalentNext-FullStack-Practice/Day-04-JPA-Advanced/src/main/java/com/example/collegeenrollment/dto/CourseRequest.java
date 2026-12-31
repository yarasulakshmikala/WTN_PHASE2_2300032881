package com.example.collegeenrollment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank(message = "Course name is required")
        @Size(max = 120, message = "Course name cannot exceed 120 characters")
        String courseName,
        @NotBlank(message = "Course code is required")
        @Size(max = 20, message = "Course code cannot exceed 20 characters")
        String courseCode,
        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits cannot exceed 10")
        Integer credits) {
}
