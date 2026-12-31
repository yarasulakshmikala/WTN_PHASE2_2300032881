package com.example.collegeenrollment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentProfileRequest(
        @NotBlank(message = "Phone number is required")
        @Size(max = 25, message = "Phone number cannot exceed 25 characters")
        String phoneNumber,
        @NotBlank(message = "Address is required")
        @Size(max = 250, message = "Address cannot exceed 250 characters")
        String address,
        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth) {
}
