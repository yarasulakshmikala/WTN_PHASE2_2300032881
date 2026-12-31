package com.example.studentdatajpa.repository;

import com.example.studentdatajpa.entity.Student;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByDepartmentIgnoreCase(String department);

    List<Student> findByNameContainingIgnoreCase(String name);

    List<Student> findByMarksGreaterThan(BigDecimal marks);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
