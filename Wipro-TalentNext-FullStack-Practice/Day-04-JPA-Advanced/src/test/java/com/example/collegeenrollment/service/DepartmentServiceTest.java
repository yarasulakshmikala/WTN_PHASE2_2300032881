package com.example.collegeenrollment.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.collegeenrollment.dto.DepartmentRequest;
import com.example.collegeenrollment.entity.Department;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.repository.DepartmentRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import org.junit.jupiter.api.Test;

class DepartmentServiceTest {

    @Test
    void refusesDuplicateDepartmentCodeWithoutSaving() {
        DepartmentRepository departmentRepository = mock(DepartmentRepository.class);
        when(departmentRepository.existsByCodeIgnoreCase("CSE")).thenReturn(true);
        DepartmentService service = new DepartmentService(
                departmentRepository, mock(StudentRepository.class), mock(StudentService.class));

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new DepartmentRequest("Computer Science", "CSE")));

        verify(departmentRepository, never()).save(org.mockito.ArgumentMatchers.any(Department.class));
    }
}
