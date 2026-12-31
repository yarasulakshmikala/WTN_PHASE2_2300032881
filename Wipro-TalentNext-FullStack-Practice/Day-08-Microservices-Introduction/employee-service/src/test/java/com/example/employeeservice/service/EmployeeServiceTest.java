package com.example.employeeservice.service;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentResponse;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.exception.DepartmentNotFoundException;
import com.example.employeeservice.exception.DepartmentUnavailableException;
import com.example.employeeservice.exception.DuplicateEmailException;
import com.example.employeeservice.exception.ResourceNotFoundException;
import com.example.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repository;
    @Mock
    private DepartmentClient departmentClient;
    @InjectMocks
    private EmployeeService service;

    @Test
    void createsEmployeeAfterDepartmentIsValidatedOverHttpClient() {
        EmployeeRequest request = request();
        when(repository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(departmentClient.getDepartment(7L))
                .thenReturn(new DepartmentResponse(7L, "Engineering", "ENG", "Chennai"));
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(request);

        assertEquals("asha@example.com", response.email());
        assertEquals(7L, response.departmentId());
        verify(departmentClient).getDepartment(7L);
    }

    @Test
    void duplicateEmailDoesNotCallDepartmentServiceOrSave() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.create(request()));

        verifyNoInteractions(departmentClient);
        verify(repository, never()).save(any());
    }

    @Test
    void invalidDepartmentStopsCreate() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentClient.getDepartment(7L))
                .thenThrow(new DepartmentNotFoundException("Department does not exist."));

        assertThrows(DepartmentNotFoundException.class, () -> service.create(request()));
        verify(repository, never()).save(any());
    }

    @Test
    void unavailableDepartmentServiceStopsCreate() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentClient.getDepartment(7L))
                .thenThrow(new DepartmentUnavailableException("Department Service is unavailable.", null));

        assertThrows(DepartmentUnavailableException.class, () -> service.create(request()));
        verify(repository, never()).save(any());
    }

    @Test
    void missingEmployeeIsReported() {
        when(repository.findById(44L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(44L));
    }

    @Test
    void updatesEmployeeOnlyAfterDepartmentValidation() {
        Employee employee = new Employee("Asha Rao", "asha@example.com", 7L,
                "Developer", new BigDecimal("85000"));
        when(repository.findById(10L)).thenReturn(Optional.of(employee));
        when(repository.existsByEmailIgnoreCaseAndIdNot("asha@example.com", 10L)).thenReturn(false);
        when(departmentClient.getDepartment(7L))
                .thenReturn(new DepartmentResponse(7L, "Engineering", "ENG", "Chennai"));
        when(repository.save(employee)).thenReturn(employee);

        var response = service.update(10L, request());

        assertEquals("Developer", response.designation());
        verify(repository).save(employee);
    }

    @Test
    void listsEmployeesAndFiltersByDepartment() {
        Employee employee = new Employee("Asha Rao", "asha@example.com", 7L,
                "Developer", new BigDecimal("85000"));
        when(repository.findAll()).thenReturn(List.of(employee));
        when(repository.findByDepartmentId(7L)).thenReturn(List.of(employee));

        assertEquals(1, service.findAll().size());
        assertEquals(7L, service.findByDepartmentId(7L).getFirst().departmentId());
    }

    @Test
    void combinesEmployeeAndDepartmentDetails() {
        when(repository.findById(10L)).thenReturn(Optional.of(new Employee("Asha Rao",
                "asha@example.com", 7L, "Developer", new BigDecimal("85000"))));
        when(departmentClient.getDepartment(7L))
                .thenReturn(new DepartmentResponse(7L, "Engineering", "ENG", "Chennai"));

        var details = service.findDetails(10L);

        assertEquals("Asha Rao", details.employee().name());
        assertEquals("Engineering", details.department().departmentName());
    }

    @Test
    void deletesExistingEmployee() {
        Employee employee = new Employee("Asha Rao", "asha@example.com", 7L,
                "Developer", new BigDecimal("85000"));
        when(repository.findById(10L)).thenReturn(Optional.of(employee));

        service.delete(10L);

        verify(repository).delete(employee);
    }

    private EmployeeRequest request() {
        return new EmployeeRequest("Asha Rao", "asha@example.com", 7L,
                "Developer", new BigDecimal("85000"));
    }
}
