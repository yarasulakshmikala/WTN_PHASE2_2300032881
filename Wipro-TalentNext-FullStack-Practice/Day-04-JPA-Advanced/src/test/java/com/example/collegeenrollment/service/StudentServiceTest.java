package com.example.collegeenrollment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.collegeenrollment.dto.StudentRequest;
import com.example.collegeenrollment.entity.Course;
import com.example.collegeenrollment.entity.Department;
import com.example.collegeenrollment.entity.Student;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.repository.CourseRepository;
import com.example.collegeenrollment.repository.DepartmentRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentServiceTest {

    private StudentRepository studentRepository;
    private DepartmentRepository departmentRepository;
    private CourseRepository courseRepository;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        courseRepository = mock(CourseRepository.class);
        studentService = new StudentService(studentRepository, departmentRepository, courseRepository);
    }

    @Test
    void createsStudentWithDepartmentAndOptionalProfile() {
        Department department = new Department("Computer Science", "CSE");
        when(studentRepository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = studentService.create(new StudentRequest(
                "Asha Rao",
                "asha@example.com",
                2L,
                new com.example.collegeenrollment.dto.StudentProfileRequest(
                        "555-0101", "12 Main Street", java.time.LocalDate.of(2002, 5, 10))));

        assertEquals("Asha Rao", result.name());
        assertEquals("CSE", result.department().code());
        assertEquals("555-0101", result.profile().phoneNumber());
    }

    @Test
    void refusesDuplicateStudentEmailWithoutSaving() {
        when(studentRepository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> studentService.create(new StudentRequest("Asha", "asha@example.com", 2L, null)));

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void enrollmentAndRemovalKeepBothJavaSidesInSync() {
        Student student = new Student("Asha", "asha@example.com", new Department("Science", "SCI"));
        Course course = new Course("JPA", "JPA101", 4);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course));
        when(studentRepository.save(student)).thenReturn(student);

        studentService.enroll(1L, 3L);
        assertTrue(student.getCourses().contains(course));
        assertTrue(course.getStudents().contains(student));

        studentService.removeEnrollment(1L, 3L);
        assertTrue(student.getCourses().isEmpty());
        assertTrue(course.getStudents().isEmpty());
        verify(studentRepository, org.mockito.Mockito.times(2)).save(student);
    }
}
