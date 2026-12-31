package com.example.employeeservice.dto;

import java.math.BigDecimal;

public record EmployeeResponse(Long id, String name, String email, String designation,
                               BigDecimal salary, Long departmentId) {
}
