package com.example.departmentservice.service;

import com.example.departmentservice.dto.DepartmentRequest;
import com.example.departmentservice.dto.DepartmentResponse;
import com.example.departmentservice.entity.Department;
import com.example.departmentservice.exception.ResourceNotFoundException;
import com.example.departmentservice.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public DepartmentResponse create(DepartmentRequest request) {
        return toResponse(repository.save(new Department(request.name(), request.description())));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return toResponse(requireDepartment(id));
    }

    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = requireDepartment(id);
        department.update(request.name(), request.description());
        return toResponse(repository.save(department));
    }

    public void delete(Long id) {
        repository.delete(requireDepartment(id));
    }

    private Department requireDepartment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + id + " was not found."));
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(department.getId(), department.getName(), department.getDescription());
    }
}
