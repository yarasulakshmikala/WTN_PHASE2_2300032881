package com.example.studentrestadvanced.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.clearInvocations;

import com.example.studentrestadvanced.dto.PageResponse;
import com.example.studentrestadvanced.dto.StudentDTO;
import com.example.studentrestadvanced.exception.StudentNotFoundException;
import com.example.studentrestadvanced.model.Student;
import com.example.studentrestadvanced.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

class StudentServiceTest {

    private StudentRepository repository;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(StudentRepository.class);
        service = new StudentService(repository);
    }

    @Test
    void createsStudentAndReturnsGeneratedId() {
        when(repository.save(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setStudentId(7L);
            return student;
        });

        StudentDTO result = service.createStudent(studentDTO(null, "Lakshmi", "CSE", "lakshmi@example.com", "89.50"));

        assertEquals(7L, result.getStudentId());
        assertEquals("Lakshmi", result.getStudentName());
        assertEquals(new BigDecimal("89.50"), result.getMarks());
    }

    @Test
    void retrievesStudentAndThrowsWhenMissing() {
        when(repository.findById(3L)).thenReturn(Optional.of(
                student(3L, "Asha", "ECE", "asha@example.com", "78.00")));

        assertEquals("Asha", service.getStudentById(3L).getStudentName());
        when(repository.findById(44L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.getStudentById(44L));
    }

    @Test
    void updatesExistingStudentAndDoesNotSaveMissingStudent() {
        Student stored = student(2L, "Before", "CSE", "before@example.com", "65.00");
        when(repository.findById(2L)).thenReturn(Optional.of(stored));
        when(repository.save(stored)).thenReturn(stored);

        StudentDTO result = service.updateStudent(
                2L, studentDTO(null, "After", "IT", "after@example.com", "91.25"));

        assertEquals("After", result.getStudentName());
        assertEquals("IT", result.getDepartment());
        assertEquals(new BigDecimal("91.25"), result.getMarks());
        verify(repository).save(stored);
        clearInvocations(repository);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class,
                () -> service.updateStudent(99L, studentDTO(null, "X", "CSE", "x@example.com", "50")));
        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void deletesExistingStudentAndRejectsMissingStudent() {
        Student stored = student(5L, "Kiran", "ME", "kiran@example.com", "70");
        when(repository.findById(5L)).thenReturn(Optional.of(stored));
        service.deleteStudent(5L);
        verify(repository).delete(stored);

        when(repository.findById(6L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.deleteStudent(6L));
    }

    @Test
    void returnsPaginationMetadataFromRepositoryPage() {
        var pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "marks"));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(
                List.of(student(3L, "C", "CSE", "c@example.com", "90")),
                pageable,
                5));

        PageResponse<StudentDTO> result = service.getStudents(pageable, "marks", "desc");

        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(5, result.totalElements());
        assertEquals(3, result.totalPages());
        assertEquals("marks", result.sortBy());
        assertEquals("desc", result.direction());
        assertFalse(result.first());
        assertFalse(result.last());
    }

    @Test
    void delegatesNameDepartmentAndMarksQueries() {
        when(repository.searchByName("Lakshmi")).thenReturn(List.of(
                student(1L, "Lakshmi Rao", "CSE", "lakshmi@example.com", "85")));
        when(repository.findByDepartment("CSE")).thenReturn(List.of());
        when(repository.findByMarksRange(new BigDecimal("60"), new BigDecimal("90"))).thenReturn(List.of());
        when(repository.findWithMarksAtLeast(new BigDecimal("75"))).thenReturn(List.of());

        assertEquals(1, service.searchByName("Lakshmi").size());
        assertTrue(service.findByDepartment("CSE").isEmpty());
        assertTrue(service.findByMarksRange(new BigDecimal("60"), new BigDecimal("90")).isEmpty());
        assertTrue(service.findWithMarksAtLeast(new BigDecimal("75")).isEmpty());

        verify(repository).searchByName("Lakshmi");
        verify(repository).findByDepartment("CSE");
        verify(repository).findByMarksRange(new BigDecimal("60"), new BigDecimal("90"));
        verify(repository).findWithMarksAtLeast(new BigDecimal("75"));
    }

    private StudentDTO studentDTO(
            Long id, String name, String department, String email, String marks) {
        return new StudentDTO(id, name, department, email, new BigDecimal(marks));
    }

    private Student student(
            Long id, String name, String department, String email, String marks) {
        return new Student(id, name, department, email, new BigDecimal(marks));
    }
}
