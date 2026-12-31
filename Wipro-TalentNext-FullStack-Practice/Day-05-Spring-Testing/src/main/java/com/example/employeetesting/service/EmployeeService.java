package com.example.employeetesting.service;

import com.example.employeetesting.dto.EmployeeRequest;
import com.example.employeetesting.dto.EmployeeResponse;
import com.example.employeetesting.entity.Employee;
import com.example.employeetesting.exception.DuplicateEmailException;
import com.example.employeetesting.exception.EmployeeNotFoundException;
import com.example.employeetesting.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.util.List;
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
        return toResponse(employeeRepository.save(toEntity(request)));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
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
        employee.setSalary(request.salary());
        employee.setDesignation(request.designation());
        return toResponse(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        employeeRepository.delete(getEmployee(id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCaseOrderByNameAsc(department)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDesignation(String designation) {
        return employeeRepository.findByDesignationIgnoreCaseOrderByNameAsc(designation)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findEarningAbove(BigDecimal salary) {
        return employeeRepository.findBySalaryGreaterThanOrderBySalaryDesc(salary)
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

    private Employee toEntity(EmployeeRequest request) {
        return new Employee(
                request.name(), request.email(), request.department(), request.salary(), request.designation());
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
