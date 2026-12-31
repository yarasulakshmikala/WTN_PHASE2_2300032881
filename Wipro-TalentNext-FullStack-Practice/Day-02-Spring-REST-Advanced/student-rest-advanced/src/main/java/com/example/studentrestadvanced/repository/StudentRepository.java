package com.example.studentrestadvanced.repository;

import com.example.studentrestadvanced.model.Student;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("""
            select student from Student student
            where lower(student.studentName) like lower(concat('%', :name, '%'))
            order by student.studentName
            """)
    List<Student> searchByName(@Param("name") String name);

    @Query("""
            select student from Student student
            where lower(student.department) = lower(:department)
            order by student.studentName
            """)
    List<Student> findByDepartment(@Param("department") String department);

    @Query("""
            select student from Student student
            where student.marks between :minimum and :maximum
            order by student.marks desc
            """)
    List<Student> findByMarksRange(
            @Param("minimum") BigDecimal minimum,
            @Param("maximum") BigDecimal maximum);

    @Query("""
            select student from Student student
            where student.marks >= :minimum
            order by student.marks desc
            """)
    List<Student> findWithMarksAtLeast(@Param("minimum") BigDecimal minimum);
}
