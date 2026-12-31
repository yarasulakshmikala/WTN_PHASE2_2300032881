package com.example.secureemployeeapi.service;

import com.example.secureemployeeapi.dto.EmployeeRequest;
import com.example.secureemployeeapi.dto.EmployeeResponse;
import com.example.secureemployeeapi.entity.Employee;
import com.example.secureemployeeapi.exception.DuplicateEmailException;
import com.example.secureemployeeapi.exception.EmployeeNotFoundException;
import com.example.secureemployeeapi.repository.EmployeeRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse create(EmployeeRequest request) {
        ensureEmailAvailable(request.email(), null);
        Employee employee = new Employee(
                request.name(), request.email(), request.department(), request.salary(), request.designation());
        return toResponse(employeeRepository.save(employee));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEmployee(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        ensureEmailAvailable(request.email(), id);
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setSalary(request.salary());
        employee.setDesignation(request.designation());
        return toResponse(employeeRepository.save(employee));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        employeeRepository.delete(getEmployee(id));
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCaseOrderByNameAsc(department)
                .stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDesignation(String designation) {
        return employeeRepository.findByDesignationIgnoreCaseOrderByNameAsc(designation)
                .stream().map(this::toResponse).toList();
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        boolean used = currentId == null
                ? employeeRepository.existsByEmailIgnoreCase(email)
                : employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, currentId);
        if (used) {
            throw new DuplicateEmailException(email);
        }
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getDesignation());
    }
}
