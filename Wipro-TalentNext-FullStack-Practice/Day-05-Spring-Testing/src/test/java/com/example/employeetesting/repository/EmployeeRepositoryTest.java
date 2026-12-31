package com.example.employeetesting.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.employeetesting.entity.Employee;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @Test
    void savesAndFindsEmployeeByIdAndEmail() {
        Employee saved = repository.saveAndFlush(
                employee("Asha Rao", "asha@example.com", "Engineering", "92000", "Developer"));

        assertTrue(saved.getId() > 0);
        assertEquals("Asha Rao", repository.findById(saved.getId()).orElseThrow().getName());
        assertEquals(saved.getId(), repository.findByEmailIgnoreCase("ASHA@example.com").orElseThrow().getId());
    }

    @Test
    void findsEmployeesByDepartmentDesignationAndSalary() {
        repository.saveAll(List.of(
                employee("Asha Rao", "asha@example.com", "Engineering", "92000", "Developer"),
                employee("Ravi Kumar", "ravi@example.com", "Engineering", "78000", "Tester"),
                employee("Mira Das", "mira@example.com", "Finance", "97000", "Developer")));
        repository.flush();

        assertEquals(2, repository.findByDepartmentIgnoreCaseOrderByNameAsc("engineering").size());
        assertEquals(2, repository.findByDesignationIgnoreCaseOrderByNameAsc("DEVELOPER").size());
        assertEquals(
                List.of("Mira Das", "Asha Rao"),
                repository.findBySalaryGreaterThanOrderBySalaryDesc(new BigDecimal("80000"))
                        .stream().map(Employee::getName).toList());
    }

    @Test
    void deletesEmployee() {
        Employee employee = repository.saveAndFlush(
                employee("Kiran", "kiran@example.com", "HR", "60000", "Analyst"));

        repository.deleteById(employee.getId());
        repository.flush();

        assertFalse(repository.existsById(employee.getId()));
    }

    @Test
    void databaseRejectsDuplicateEmail() {
        repository.saveAndFlush(employee("Asha", "asha@example.com", "CSE", "92000", "Developer"));

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(
                employee("Asha Two", "asha@example.com", "IT", "82000", "Engineer")));
    }

    private Employee employee(
            String name, String email, String department, String salary, String designation) {
        return new Employee(name, email, department, new BigDecimal(salary), designation);
    }
}
