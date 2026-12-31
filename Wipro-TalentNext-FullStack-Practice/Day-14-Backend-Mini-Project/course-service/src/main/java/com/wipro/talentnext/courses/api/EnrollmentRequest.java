package com.wipro.talentnext.courses.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnrollmentRequest(@NotNull @Positive Long studentId) {
}
