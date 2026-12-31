package com.example.secureemployeeapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.secureemployeeapi.dto.EmployeeRequest;
import com.example.secureemployeeapi.dto.EmployeeResponse;
import com.example.secureemployeeapi.entity.Employee;
import com.example.secureemployeeapi.exception.DuplicateEmailException;
import com.example.secureemployeeapi.exception.EmployeeNotFoundException;
import com.example.secureemployeeapi.repository.EmployeeRepository;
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
    void createsEmployee() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(1L);
            return employee;
        });

        EmployeeResponse result = service.create(request("Asha", "asha@example.com", "Engineering", "90000", "Developer"));

        assertEquals(1L, result.id());
        assertEquals("Asha", result.name());
    }

    @Test
    void preventsDuplicateEmployeeEmail() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.create(request("Asha", "asha@example.com", "Engineering", "90000", "Developer")));

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void getsEmployeeByIdAndThrowsWhenMissing() {
        when(repository.findById(3L)).thenReturn(Optional.of(
                employee(3L, "Asha", "asha@example.com", "Engineering", "90000", "Developer")));
        assertEquals("Asha", service.findById(3L).name());

        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> service.findById(404L));
    }

    @Test
    void updatesEmployeeFields() {
        Employee stored = employee(4L, "Before", "before@example.com", "Engineering", "70000", "Intern");
        when(repository.findById(4L)).thenReturn(Optional.of(stored));
        when(repository.existsByEmailIgnoreCaseAndIdNot("after@example.com", 4L)).thenReturn(false);
        when(repository.save(stored)).thenReturn(stored);

        EmployeeResponse updated = service.update(
                4L, request("After", "after@example.com", "Platform", "95000", "Engineer"));

        assertEquals("After", updated.name());
        assertEquals("Platform", updated.department());
        assertEquals(new BigDecimal("95000"), updated.salary());
        assertEquals("Engineer", updated.designation());
        verify(repository).save(stored);
    }

    @Test
    void deletesEmployee() {
        Employee stored = employee(5L, "Asha", "asha@example.com", "CSE", "90000", "Developer");
        when(repository.findById(5L)).thenReturn(Optional.of(stored));

        service.delete(5L);

        verify(repository).delete(stored);
    }

    @Test
    void returnsAllEmployees() {
        when(repository.findAll()).thenReturn(List.of(
                employee(1L, "Asha", "asha@example.com", "Engineering", "90000", "Developer")));

        assertEquals(1, service.findAll().size());
        verify(repository).findAll();
    }

    @Test
    void supportsDepartmentAndDesignationSearch() {
        when(repository.findByDepartmentIgnoreCaseOrderByNameAsc("Engineering"))
                .thenReturn(List.of(employee(1L, "Asha", "asha@example.com", "Engineering", "90000", "Developer")));
        when(repository.findByDesignationIgnoreCaseOrderByNameAsc("Developer"))
                .thenReturn(List.of(employee(1L, "Asha", "asha@example.com", "Engineering", "90000", "Developer")));

        assertEquals(1, service.findByDepartment("Engineering").size());
        assertEquals(1, service.findByDesignation("Developer").size());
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
