package com.wipro.talentnext.courses.api;

import com.wipro.talentnext.courses.domain.Enrollment;
import java.time.Instant;

public record EnrollmentResponse(Long id, Long courseId, Long studentId, Instant enrolledAt) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(enrollment.getId(), enrollment.getCourse().getId(),
                enrollment.getStudentId(), enrollment.getEnrolledAt());
    }
}
