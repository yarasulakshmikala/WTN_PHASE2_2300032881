package com.wipro.talentnext.courses.repository;

import com.wipro.talentnext.courses.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
    List<Enrollment> findByCourseIdOrderByEnrolledAt(Long courseId);
}
