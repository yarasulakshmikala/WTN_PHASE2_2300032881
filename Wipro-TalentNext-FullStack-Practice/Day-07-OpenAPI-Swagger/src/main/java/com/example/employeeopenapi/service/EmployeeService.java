package com.example.employeeopenapi.service;

import com.example.employeeopenapi.dto.EmployeeRequest;
import com.example.employeeopenapi.dto.EmployeeResponse;
import com.example.employeeopenapi.dto.PageResponse;
import com.example.employeeopenapi.entity.Employee;
import com.example.employeeopenapi.exception.DuplicateEmailException;
import com.example.employeeopenapi.exception.EmployeeNotFoundException;
import com.example.employeeopenapi.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        ensureEmailAvailable(request.email(), null);
        Employee employee = new Employee(
                request.name(), request.email(), request.department(), request.designation(), request.salary());
        return toResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Pageable pageable, String sortBy, String direction) {
        return toPageResponse(employeeRepository.findAll(pageable), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEmployee(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        ensureEmailAvailable(request.email(), id);
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setSalary(request.salary());
        return toResponse(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        employeeRepository.delete(getEmployee(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findByDepartment(
            String department, Pageable pageable, String sortBy, String direction) {
        return toPageResponse(employeeRepository.findByDepartmentIgnoreCase(department, pageable), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findByDesignation(
            String designation, Pageable pageable, String sortBy, String direction) {
        return toPageResponse(employeeRepository.findByDesignationIgnoreCase(designation, pageable), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findByName(
            String name, Pageable pageable, String sortBy, String direction) {
        return toPageResponse(employeeRepository.findByNameContainingIgnoreCase(name, pageable), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findBySalaryRange(
            BigDecimal min, BigDecimal max, Pageable pageable, String sortBy, String direction) {
        return toPageResponse(employeeRepository.findBySalaryBetween(min, max, pageable), sortBy, direction);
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

    private PageResponse<EmployeeResponse> toPageResponse(Page<Employee> page, String sortBy, String direction) {
        List<EmployeeResponse> content = page.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                sortBy,
                direction);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary());
    }
}
