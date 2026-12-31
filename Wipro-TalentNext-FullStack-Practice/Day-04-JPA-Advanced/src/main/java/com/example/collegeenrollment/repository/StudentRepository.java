package com.example.collegeenrollment.repository;

import com.example.collegeenrollment.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Override
    @EntityGraph(attributePaths = {"department", "profile"})
    List<Student> findAll();

    @Override
    @EntityGraph(attributePaths = {"department", "profile"})
    Optional<Student> findById(Long id);

    @EntityGraph(attributePaths = {"department", "profile"})
    List<Student> findByDepartment_Id(Long departmentId);

    @EntityGraph(attributePaths = {"department", "profile"})
    List<Student> findByCourses_Id(Long courseId);
}
