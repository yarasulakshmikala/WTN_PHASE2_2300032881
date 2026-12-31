package com.example.collegeenrollment.dto;

import java.time.LocalDate;

public record StudentProfileResponse(Long id, String phoneNumber, String address, LocalDate dateOfBirth) {
}
