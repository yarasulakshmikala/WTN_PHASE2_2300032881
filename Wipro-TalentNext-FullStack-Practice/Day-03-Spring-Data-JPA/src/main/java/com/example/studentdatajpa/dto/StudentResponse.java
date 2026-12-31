package com.example.studentdatajpa.dto;

import java.math.BigDecimal;

public record StudentResponse(Long id, String name, String email, String department, BigDecimal marks) {
}
