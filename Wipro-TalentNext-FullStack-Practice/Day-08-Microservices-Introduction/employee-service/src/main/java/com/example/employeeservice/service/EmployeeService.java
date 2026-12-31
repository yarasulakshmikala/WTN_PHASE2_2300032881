package com.example.employeeservice.service;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentResponse;
import com.example.employeeservice.dto.EmployeeDetailsResponse;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.dto.EmployeeResponse;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.exception.DuplicateEmailException;
import com.example.employeeservice.exception.ResourceNotFoundException;
import com.example.employeeservice.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {
    private final EmployeeRepository repository;
    private final DepartmentClient departmentClient;

    public EmployeeService(EmployeeRepository repository, DepartmentClient departmentClient) {
        this.repository = repository;
        this.departmentClient = departmentClient;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateEmailException("An employee with this email already exists.");
        }
        departmentClient.getDepartment(request.departmentId());
        Employee employee = new Employee(request.name(), request.email(), request.departmentId(),
                request.designation(), request.salary());
        return toResponse(repository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(requireEmployee(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = requireEmployee(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException("An employee with this email already exists.");
        }
        departmentClient.getDepartment(request.departmentId());
        employee.update(request.name(), request.email(), request.departmentId(),
                request.designation(), request.salary());
        return toResponse(repository.save(employee));
    }

    public void delete(Long id) {
        repository.delete(requireEmployee(id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDepartmentId(Long departmentId) {
        return repository.findByDepartmentId(departmentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeDetailsResponse findDetails(Long id) {
        EmployeeResponse employee = toResponse(requireEmployee(id));
        DepartmentResponse department = departmentClient.getDepartment(employee.departmentId());
        return new EmployeeDetailsResponse(employee, department);
    }

    private Employee requireEmployee(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " was not found."));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getName(), employee.getEmail(),
                employee.getDepartmentId(), employee.getDesignation(), employee.getSalary());
    }
}
