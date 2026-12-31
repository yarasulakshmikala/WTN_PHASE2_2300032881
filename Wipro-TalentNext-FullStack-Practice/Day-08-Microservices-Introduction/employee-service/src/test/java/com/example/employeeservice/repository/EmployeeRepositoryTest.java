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
    void savesAndFindsEmployeesByDepartment() {
        repository.saveAndFlush(new Employee("Asha Rao", "asha@example.com", 12L,
                "Developer", new BigDecimal("85000")));

        assertTrue(repository.existsByEmailIgnoreCase("ASHA@example.com"));
        assertEquals(1, repository.findByDepartmentId(12L).size());
        assertEquals("Asha Rao", repository.findAll().getFirst().getName());
    }
}
