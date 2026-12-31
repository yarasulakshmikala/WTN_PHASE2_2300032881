package com.example.employeeservice.service;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentResponse;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.exception.DepartmentNotFoundException;
import com.example.employeeservice.exception.DepartmentUnavailableException;
import com.example.employeeservice.exception.DuplicateEmailException;
import com.example.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    void createsEmployeeOnlyAfterDepartmentLookupSucceeds() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentClient.getDepartment(4L))
                .thenReturn(new DepartmentResponse(4L, "Engineering", "Builds products"));
        when(repository.save(any(Employee.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.create(request(4L));

        assertEquals("Asha Rao", result.name());
        verify(departmentClient).getDepartment(4L);
    }

    @Test
    void refusesDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.create(request(4L)));
        verifyNoInteractions(departmentClient);
    }

    @Test
    void propagatesMissingDepartmentWithoutSavingEmployee() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentClient.getDepartment(4L))
                .thenThrow(new DepartmentNotFoundException("Department does not exist."));

        assertThrows(DepartmentNotFoundException.class, () -> service.create(request(4L)));
        verify(repository, never()).save(any());
    }

    @Test
    void propagatesDiscoveryFailureWithoutSavingEmployee() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentClient.getDepartment(4L))
                .thenThrow(new DepartmentUnavailableException("No service instance.", null));

        assertThrows(DepartmentUnavailableException.class, () -> service.create(request(4L)));
        verify(repository, never()).save(any());
    }

    @Test
    void returnsEmployeeAndDepartmentDetails() {
        when(repository.findById(8L)).thenReturn(Optional.of(new Employee("Asha Rao",
                "asha@example.com", "Developer", new BigDecimal("85000"), 4L)));
        when(departmentClient.getDepartment(4L))
                .thenReturn(new DepartmentResponse(4L, "Engineering", "Builds products"));

        var result = service.findDetails(8L);

        assertEquals("Engineering", result.department().name());
        assertEquals("Asha Rao", result.employee().name());
    }

    @Test
    void filtersEmployeesByDepartmentId() {
        when(repository.findByDepartmentId(4L)).thenReturn(List.of(new Employee("Asha Rao",
                "asha@example.com", "Developer", new BigDecimal("85000"), 4L)));

        assertEquals(1, service.findByDepartmentId(4L).size());
    }

    private EmployeeRequest request(Long departmentId) {
        return new EmployeeRequest("Asha Rao", "asha@example.com", "Developer",
                new BigDecimal("85000"), departmentId);
    }
}
