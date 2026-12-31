package com.example.employeeopenapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.employeeopenapi.dto.EmployeeRequest;
import com.example.employeeopenapi.dto.EmployeeResponse;
import com.example.employeeopenapi.dto.PageResponse;
import com.example.employeeopenapi.entity.Employee;
import com.example.employeeopenapi.exception.DuplicateEmailException;
import com.example.employeeopenapi.exception.EmployeeNotFoundException;
import com.example.employeeopenapi.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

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
            employee.setId(8L);
            return employee;
        });

        EmployeeResponse result = service.create(request("Asha Rao", "asha@example.com", "Engineering", "Developer", "92000"));

        assertEquals(8L, result.id());
        assertEquals("Asha Rao", result.name());
        assertEquals(new BigDecimal("92000"), result.salary());
    }

    @Test
    void refusesDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.create(request("Asha", "asha@example.com", "Engineering", "Developer", "92000")));

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void getsEmployeeByIdAndThrowsWhenMissing() {
        when(repository.findById(3L)).thenReturn(Optional.of(
                employee(3L, "Asha", "asha@example.com", "Engineering", "Developer", "92000")));
        assertEquals("Asha", service.findById(3L).name());

        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> service.findById(404L));
    }

    @Test
    void updatesEmployeeFields() {
        Employee stored = employee(4L, "Before", "before@example.com", "Engineering", "Intern", "60000");
        when(repository.findById(4L)).thenReturn(Optional.of(stored));
        when(repository.existsByEmailIgnoreCaseAndIdNot("after@example.com", 4L)).thenReturn(false);
        when(repository.save(stored)).thenReturn(stored);

        EmployeeResponse result = service.update(
                4L, request("After", "after@example.com", "Platform", "Engineer", "95000"));

        assertEquals("After", result.name());
        assertEquals("Platform", result.department());
        assertEquals("Engineer", result.designation());
        assertEquals(new BigDecimal("95000"), result.salary());
        verify(repository).save(stored);
    }

    @Test
    void deletesEmployee() {
        Employee stored = employee(5L, "Asha", "asha@example.com", "CSE", "Developer", "92000");
        when(repository.findById(5L)).thenReturn(Optional.of(stored));

        service.delete(5L);

        verify(repository).delete(stored);
    }

    @Test
    void returnsPageContentAndNavigationMetadata() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "salary"));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(
                List.of(employee(3L, "Mira", "mira@example.com", "Finance", "Analyst", "80000")),
                pageable,
                5));

        PageResponse<EmployeeResponse> result = service.findAll(pageable, "salary", "desc");

        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(5, result.totalElements());
        assertEquals(3, result.totalPages());
        assertEquals("salary", result.sortBy());
        assertEquals("desc", result.direction());
    }

    @Test
    void delegatesAllSearchFilters() {
        Pageable pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(List.of(
                employee(1L, "Asha", "asha@example.com", "Engineering", "Developer", "92000")), pageable, 1);
        when(repository.findByDepartmentIgnoreCase("Engineering", pageable)).thenReturn(page);
        when(repository.findByDesignationIgnoreCase("Developer", pageable)).thenReturn(page);
        when(repository.findByNameContainingIgnoreCase("Asha", pageable)).thenReturn(page);
        when(repository.findBySalaryBetween(new BigDecimal("50000"), new BigDecimal("100000"), pageable))
                .thenReturn(page);

        assertEquals(1, service.findByDepartment("Engineering", pageable, "name", "asc").content().size());
        assertEquals(1, service.findByDesignation("Developer", pageable, "name", "asc").content().size());
        assertEquals(1, service.findByName("Asha", pageable, "name", "asc").content().size());
        assertEquals(1, service.findBySalaryRange(
                new BigDecimal("50000"), new BigDecimal("100000"), pageable, "salary", "asc").content().size());
    }

    private EmployeeRequest request(
            String name, String email, String department, String designation, String salary) {
        return new EmployeeRequest(name, email, department, designation, new BigDecimal(salary));
    }

    private Employee employee(
            Long id, String name, String email, String department, String designation, String salary) {
        Employee employee = new Employee(name, email, department, designation, new BigDecimal(salary));
        employee.setId(id);
        return employee;
    }
}
