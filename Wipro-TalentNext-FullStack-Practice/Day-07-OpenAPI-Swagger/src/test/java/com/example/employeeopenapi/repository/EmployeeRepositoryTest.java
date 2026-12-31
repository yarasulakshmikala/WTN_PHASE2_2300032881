package com.example.employeeopenapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.employeeopenapi.entity.Employee;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @Test
    void savesAndFindsEmployeeByIdAndEmail() {
        Employee employee = repository.saveAndFlush(
                employee("Asha Rao", "asha@example.com", "Engineering", "Developer", "92000"));

        assertTrue(employee.getId() > 0);
        assertEquals("Asha Rao", repository.findById(employee.getId()).orElseThrow().getName());
        assertEquals(employee.getId(), repository.findByEmailIgnoreCase("ASHA@example.com").orElseThrow().getId());
    }

    @Test
    void derivedSearchesFilterDepartmentDesignationNameAndSalaryRange() {
        repository.saveAll(List.of(
                employee("Asha Rao", "asha@example.com", "Engineering", "Developer", "92000"),
                employee("Ravi Kumar", "ravi@example.com", "Engineering", "Tester", "78000"),
                employee("Mira Das", "mira@example.com", "Finance", "Developer", "97000")));
        repository.flush();

        assertEquals(2, repository.findByDepartmentIgnoreCase("engineering", PageRequest.of(0, 5)).getTotalElements());
        assertEquals(2, repository.findByDesignationIgnoreCase("DEVELOPER", PageRequest.of(0, 5)).getTotalElements());
        assertEquals(1, repository.findByNameContainingIgnoreCase("mira", PageRequest.of(0, 5)).getTotalElements());
        assertEquals(
                List.of("Mira Das", "Asha Rao"),
                repository.findBySalaryBetween(new BigDecimal("90000"), new BigDecimal("100000"),
                                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "salary")))
                        .getContent().stream().map(Employee::getName).toList());
    }

    @Test
    void pageableQuerySortsAndLimitsResults() {
        repository.saveAll(List.of(
                employee("Asha", "asha@example.com", "Engineering", "Developer", "92000"),
                employee("Ravi", "ravi@example.com", "Engineering", "Tester", "78000"),
                employee("Mira", "mira@example.com", "Finance", "Analyst", "97000")));
        repository.flush();

        var page = repository.findAll(PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "salary")));

        assertEquals(1, page.getNumberOfElements());
        assertEquals("Mira", page.getContent().getFirst().getName());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void databaseRejectsDuplicateEmail() {
        repository.saveAndFlush(employee("Asha", "asha@example.com", "Engineering", "Developer", "92000"));

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(
                employee("Another Asha", "asha@example.com", "Platform", "Engineer", "90000")));
    }

    @Test
    void deletesEmployeeById() {
        Employee saved = repository.saveAndFlush(
                employee("Kiran", "kiran@example.com", "HR", "Analyst", "65000"));

        repository.deleteById(saved.getId());
        repository.flush();

        assertFalse(repository.existsById(saved.getId()));
    }

    private Employee employee(
            String name, String email, String department, String designation, String salary) {
        return new Employee(name, email, department, designation, new BigDecimal(salary));
    }
}
