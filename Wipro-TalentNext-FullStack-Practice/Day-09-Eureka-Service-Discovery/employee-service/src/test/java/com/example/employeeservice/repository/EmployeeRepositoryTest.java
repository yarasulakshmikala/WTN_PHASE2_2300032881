package com.example.employeeservice.repository;

import com.example.employeeservice.entity.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class EmployeeRepositoryTest {
    @Autowired
    private EmployeeRepository repository;

    @Test
    void savesAndSearchesEmployeeByDepartment() {
        repository.saveAndFlush(new Employee("Asha Rao", "asha@example.com", "Developer",
                new BigDecimal("85000"), 4L));

        assertEquals("Asha Rao", repository.findAll().getFirst().getName());
        assertEquals(1, repository.findByDepartmentId(4L).size());
        assertTrue(repository.existsByEmailIgnoreCase("ASHA@example.com"));
    }
}
