package com.example.collegeenrollment.dto;

public record StudentResponse(
        Long id,
        String name,
        String email,
        DepartmentResponse department,
        StudentProfileResponse profile) {
}
