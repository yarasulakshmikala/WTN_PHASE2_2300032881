package com.example.secureemployeeapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.secureemployeeapi.entity.Employee;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void savesAndFindsEmployeeById() {
        Employee employee = employeeRepository.saveAndFlush(
                employee("Asha", "asha@example.com", "Engineering", "92000", "Developer"));

        assertTrue(employee.getId() > 0);
        assertEquals("Asha", employeeRepository.findById(employee.getId()).orElseThrow().getName());
    }

    @Test
    void searchesByDepartmentAndDesignation() {
        employeeRepository.saveAll(List.of(
                employee("Asha", "asha@example.com", "Engineering", "92000", "Developer"),
                employee("Ravi", "ravi@example.com", "Engineering", "78000", "Tester"),
                employee("Mira", "mira@example.com", "Finance", "97000", "Developer")));
        employeeRepository.flush();

        assertEquals(2, employeeRepository.findByDepartmentIgnoreCaseOrderByNameAsc("engineering").size());
        assertEquals(2, employeeRepository.findByDesignationIgnoreCaseOrderByNameAsc("DEVELOPER").size());
    }

    @Test
    void deletesEmployee() {
        Employee employee = employeeRepository.saveAndFlush(
                employee("Kiran", "kiran@example.com", "HR", "60000", "Analyst"));

        employeeRepository.deleteById(employee.getId());
        employeeRepository.flush();

        assertFalse(employeeRepository.existsById(employee.getId()));
    }

    @Test
    void databaseEnforcesUniqueEmail() {
        employeeRepository.saveAndFlush(
                employee("Asha", "asha@example.com", "Engineering", "92000", "Developer"));

        assertThrows(DataIntegrityViolationException.class, () -> employeeRepository.saveAndFlush(
                employee("Asha Two", "asha@example.com", "Platform", "95000", "Engineer")));
    }

    private Employee employee(
            String name, String email, String department, String salary, String designation) {
        return new Employee(name, email, department, new BigDecimal(salary), designation);
    }
}
