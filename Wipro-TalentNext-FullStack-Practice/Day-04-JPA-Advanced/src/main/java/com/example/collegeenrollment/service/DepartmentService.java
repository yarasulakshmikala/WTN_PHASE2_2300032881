package com.example.collegeenrollment.service;

import com.example.collegeenrollment.dto.DepartmentRequest;
import com.example.collegeenrollment.dto.DepartmentResponse;
import com.example.collegeenrollment.dto.StudentResponse;
import com.example.collegeenrollment.entity.Department;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.exception.ResourceNotFoundException;
import com.example.collegeenrollment.repository.DepartmentRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            StudentRepository studentRepository,
            StudentService studentService) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.studentService = studentService;
    }

    public DepartmentResponse create(DepartmentRequest request) {
        ensureCodeAvailable(request.code(), null);
        return toResponse(departmentRepository.save(new Department(request.name(), request.code())));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return toResponse(getDepartment(id));
    }

    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = getDepartment(id);
        ensureCodeAvailable(request.code(), id);
        department.setName(request.name());
        department.setCode(request.code());
        return toResponse(departmentRepository.save(department));
    }

    public void delete(Long id) {
        departmentRepository.delete(getDepartment(id));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findStudents(Long departmentId) {
        getDepartment(departmentId);
        return studentRepository.findByDepartment_Id(departmentId).stream()
                .map(studentService::toResponse)
                .toList();
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + id + " was not found"));
    }

    private void ensureCodeAvailable(String code, Long currentId) {
        boolean used = currentId == null
                ? departmentRepository.existsByCodeIgnoreCase(code)
                : departmentRepository.existsByCodeIgnoreCaseAndIdNot(code, currentId);
        if (used) {
            throw new DuplicateResourceException("Department code '" + code + "' is already in use");
        }
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(department.getId(), department.getName(), department.getCode());
    }
}
