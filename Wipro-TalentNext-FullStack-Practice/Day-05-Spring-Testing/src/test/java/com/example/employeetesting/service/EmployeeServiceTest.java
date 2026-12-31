package com.example.employeetesting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.employeetesting.dto.EmployeeRequest;
import com.example.employeetesting.dto.EmployeeResponse;
import com.example.employeetesting.entity.Employee;
import com.example.employeetesting.exception.DuplicateEmailException;
import com.example.employeetesting.exception.EmployeeNotFoundException;
import com.example.employeetesting.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmployeeServiceTest {

    private EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        repository = mock(EmployeeRepository.class);
        service = new EmployeeService(repository);
    }

    @Test
    void createsEmployeeAndReturnsGeneratedId() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(7L);
            return employee;
        });

        EmployeeResponse result = service.create(request("Asha", "asha@example.com", "CSE", "92000", "Developer"));

        assertEquals(7L, result.id());
        assertEquals("Asha", result.name());
        assertEquals(new BigDecimal("92000"), result.salary());
    }

    @Test
    void rejectsDuplicateEmailWithoutSaving() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.create(request("Asha", "asha@example.com", "CSE", "92000", "Developer")));

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void getsEmployeeById() {
        when(repository.findById(3L)).thenReturn(Optional.of(
                employee(3L, "Asha", "asha@example.com", "CSE", "92000", "Developer")));

        assertEquals("Asha", service.findById(3L).name());
    }

    @Test
    void throwsWhenEmployeeIdDoesNotExist() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.findById(404L));
    }

    @Test
    void updatesAllEmployeeFields() {
        Employee stored = employee(5L, "Before", "before@example.com", "CSE", "70000", "Intern");
        when(repository.findById(5L)).thenReturn(Optional.of(stored));
        when(repository.existsByEmailIgnoreCaseAndIdNot("after@example.com", 5L)).thenReturn(false);
        when(repository.save(stored)).thenReturn(stored);

        EmployeeResponse result = service.update(
                5L, request("After", "after@example.com", "IT", "85000", "Engineer"));

        assertEquals("After", result.name());
        assertEquals("after@example.com", result.email());
        assertEquals("IT", result.department());
        assertEquals(new BigDecimal("85000"), result.salary());
        assertEquals("Engineer", result.designation());
        verify(repository).save(stored);
    }

    @Test
    void deletesExistingEmployee() {
        Employee stored = employee(9L, "Kiran", "kiran@example.com", "HR", "60000", "Analyst");
        when(repository.findById(9L)).thenReturn(Optional.of(stored));

        service.delete(9L);

        verify(repository).delete(stored);
    }

    @Test
    void returnsAllEmployees() {
        when(repository.findAll()).thenReturn(List.of(
                employee(1L, "Asha", "asha@example.com", "CSE", "92000", "Developer"),
                employee(2L, "Ravi", "ravi@example.com", "IT", "88000", "Engineer")));

        assertEquals(2, service.findAll().size());
        assertEquals("Asha", service.findAll().getFirst().name());
    }

    @Test
    void searchesByDepartment() {
        when(repository.findByDepartmentIgnoreCaseOrderByNameAsc("CSE"))
                .thenReturn(List.of(employee(1L, "Asha", "asha@example.com", "CSE", "92000", "Developer")));

        assertEquals(1, service.findByDepartment("CSE").size());
        verify(repository).findByDepartmentIgnoreCaseOrderByNameAsc("CSE");
    }

    @Test
    void searchesByDesignation() {
        when(repository.findByDesignationIgnoreCaseOrderByNameAsc("Engineer"))
                .thenReturn(List.of(employee(2L, "Ravi", "ravi@example.com", "IT", "88000", "Engineer")));

        assertEquals("Ravi", service.findByDesignation("Engineer").getFirst().name());
        verify(repository).findByDesignationIgnoreCaseOrderByNameAsc("Engineer");
    }

    @Test
    void searchesForEmployeesAboveSalaryThreshold() {
        when(repository.findBySalaryGreaterThanOrderBySalaryDesc(new BigDecimal("80000")))
                .thenReturn(List.of(employee(1L, "Asha", "asha@example.com", "CSE", "92000", "Developer")));

        assertEquals(new BigDecimal("92000"), service.findEarningAbove(new BigDecimal("80000")).getFirst().salary());
        verify(repository).findBySalaryGreaterThanOrderBySalaryDesc(new BigDecimal("80000"));
    }

    private EmployeeRequest request(
            String name, String email, String department, String salary, String designation) {
        return new EmployeeRequest(name, email, department, new BigDecimal(salary), designation);
    }

    private Employee employee(
            Long id, String name, String email, String department, String salary, String designation) {
        Employee employee = new Employee(name, email, department, new BigDecimal(salary), designation);
        employee.setId(id);
        return employee;
    }
}
