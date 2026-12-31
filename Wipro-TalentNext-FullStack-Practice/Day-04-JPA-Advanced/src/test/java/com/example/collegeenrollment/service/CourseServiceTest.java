package com.example.collegeenrollment.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.collegeenrollment.dto.CourseRequest;
import com.example.collegeenrollment.entity.Course;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.repository.CourseRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import org.junit.jupiter.api.Test;

class CourseServiceTest {

    @Test
    void refusesDuplicateCourseCodeWithoutSaving() {
        CourseRepository courseRepository = mock(CourseRepository.class);
        when(courseRepository.existsByCourseCodeIgnoreCase("JPA101")).thenReturn(true);
        CourseService service = new CourseService(
                courseRepository, mock(StudentRepository.class), mock(StudentService.class));

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new CourseRequest("Spring Data JPA", "JPA101", 4)));

        verify(courseRepository, never()).save(any(Course.class));
    }
}
