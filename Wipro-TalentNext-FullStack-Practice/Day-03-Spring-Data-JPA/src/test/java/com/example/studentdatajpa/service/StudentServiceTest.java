package com.example.studentdatajpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studentdatajpa.dto.StudentRequest;
import com.example.studentdatajpa.dto.StudentResponse;
import com.example.studentdatajpa.entity.Student;
import com.example.studentdatajpa.exception.DuplicateEmailException;
import com.example.studentdatajpa.exception.StudentNotFoundException;
import com.example.studentdatajpa.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentServiceTest {

    private StudentRepository repository;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(StudentRepository.class);
        service = new StudentService(repository);
    }

    @Test
    void createsStudentAndUsesGeneratedId() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(repository.save(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setId(7L);
            return student;
        });

        StudentResponse result = service.createStudent(request("Asha", "asha@example.com", "CSE", "89.50"));

        assertEquals(7L, result.id());
        assertEquals("Asha", result.name());
        assertEquals(new BigDecimal("89.50"), result.marks());
    }

    @Test
    void rejectsDuplicateEmailWithoutSaving() {
        when(repository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.createStudent(request("Asha", "asha@example.com", "CSE", "89.50")));

        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void getsStudentAndReportsMissingId() {
        Student stored = new Student("Asha", "asha@example.com", "CSE", new BigDecimal("89.50"));
        stored.setId(4L);
        when(repository.findById(4L)).thenReturn(Optional.of(stored));

        assertEquals("Asha", service.getStudentById(4L).name());

        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.getStudentById(404L));
    }

    @Test
    void updatesStudentFieldsAndRejectsDuplicateEmail() {
        Student stored = new Student("Before", "before@example.com", "CSE", new BigDecimal("70"));
        stored.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(stored));
        when(repository.existsByEmailIgnoreCaseAndIdNot("after@example.com", 2L)).thenReturn(false);
        when(repository.save(stored)).thenReturn(stored);

        StudentResponse result = service.updateStudent(
                2L, request("After", "after@example.com", "IT", "91.25"));

        assertEquals("After", result.name());
        assertEquals("IT", result.department());
        assertEquals(new BigDecimal("91.25"), result.marks());
        verify(repository).save(stored);

        when(repository.existsByEmailIgnoreCaseAndIdNot("used@example.com", 2L)).thenReturn(true);
        assertThrows(DuplicateEmailException.class,
                () -> service.updateStudent(2L, request("After", "used@example.com", "IT", "91.25")));
    }

    private StudentRequest request(String name, String email, String department, String marks) {
        return new StudentRequest(name, email, department, new BigDecimal(marks));
    }
}
