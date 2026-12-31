package com.wipro.talentnext.marks.repository;

import com.wipro.talentnext.marks.domain.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentIdOrderByCourseIdAscSubjectAsc(Long studentId);
    List<Mark> findByCourseIdOrderByStudentIdAscSubjectAsc(Long courseId);
}
