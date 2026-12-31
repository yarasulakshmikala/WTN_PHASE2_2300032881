package com.example.departmentservice.service;

import com.example.departmentservice.dto.DepartmentRequest;
import com.example.departmentservice.dto.DepartmentResponse;
import com.example.departmentservice.entity.Department;
import com.example.departmentservice.exception.DuplicateDepartmentException;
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
        ensureUnique(request, null);
        return toResponse(repository.save(new Department(
                request.departmentName(), request.departmentCode(), request.location())));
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
        ensureUnique(request, id);
        department.update(request.departmentName(), request.departmentCode(), request.location());
        return toResponse(repository.save(department));
    }

    public void delete(Long id) {
        repository.delete(requireDepartment(id));
    }

    private Department requireDepartment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + id + " was not found."));
    }

    private void ensureUnique(DepartmentRequest request, Long currentId) {
        boolean duplicateName = repository.existsByDepartmentNameIgnoreCase(request.departmentName())
                && (currentId == null || !repository.findById(currentId)
                .map(item -> item.getDepartmentName().equalsIgnoreCase(request.departmentName())).orElse(false));
        boolean duplicateCode = repository.existsByDepartmentCodeIgnoreCase(request.departmentCode())
                && (currentId == null || !repository.findById(currentId)
                .map(item -> item.getDepartmentCode().equalsIgnoreCase(request.departmentCode())).orElse(false));
        if (duplicateName || duplicateCode) {
            throw new DuplicateDepartmentException("Department name and code must be unique.");
        }
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(department.getId(), department.getDepartmentName(),
                department.getDepartmentCode(), department.getLocation());
    }
}
