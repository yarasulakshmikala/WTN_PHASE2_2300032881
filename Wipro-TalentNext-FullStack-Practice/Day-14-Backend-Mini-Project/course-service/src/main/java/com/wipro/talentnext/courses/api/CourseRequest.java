package com.wipro.talentnext.courses.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseRequest(@NotBlank @Size(max = 140) String courseName,
                            @NotBlank @Size(max = 30) String courseCode,
                            @Size(max = 1000) String description,
                            @Min(1) @Max(30) int credits) {
}
