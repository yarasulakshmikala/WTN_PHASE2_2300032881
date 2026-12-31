package com.example.studentdatajpa.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.studentdatajpa.entity.Student;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @Test
    void derivedMethodsFindByDepartmentNameAndMarks() {
        repository.saveAll(List.of(
                new Student("Asha Rao", "asha@example.com", "CSE", new BigDecimal("89.50")),
                new Student("Ravi Kumar", "ravi@example.com", "cse", new BigDecimal("74.00")),
                new Student("Mira Das", "mira@example.com", "ECE", new BigDecimal("91.00"))));

        assertEquals(2, repository.findByDepartmentIgnoreCase("CSE").size());
        assertEquals(1, repository.findByNameContainingIgnoreCase("asha").size());
        assertEquals(
                List.of("Asha Rao", "Mira Das"),
                repository.findByMarksGreaterThan(new BigDecimal("80")).stream()
                        .map(Student::getName)
                        .sorted()
                        .toList());
    }
}
