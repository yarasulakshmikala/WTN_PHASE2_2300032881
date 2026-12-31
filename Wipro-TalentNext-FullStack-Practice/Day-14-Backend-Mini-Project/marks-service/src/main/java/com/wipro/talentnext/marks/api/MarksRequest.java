package com.wipro.talentnext.marks.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MarksRequest(@NotNull @Positive Long studentId,
                           @NotNull @Positive Long courseId,
                           @NotBlank @Size(max = 120) String subject,
                           @NotNull @DecimalMin("0.00") BigDecimal marksObtained,
                           @NotNull @DecimalMin(value = "0.01") BigDecimal maximumMarks) {
}
