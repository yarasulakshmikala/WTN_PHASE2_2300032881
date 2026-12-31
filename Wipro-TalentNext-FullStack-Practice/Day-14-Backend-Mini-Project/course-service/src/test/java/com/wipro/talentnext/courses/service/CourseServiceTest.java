package com.wipro.talentnext.courses.service;

import com.wipro.talentnext.courses.api.CourseRequest;
import com.wipro.talentnext.courses.api.EnrollmentRequest;
import com.wipro.talentnext.courses.client.StudentServiceClient;
import com.wipro.talentnext.courses.domain.Course;
import com.wipro.talentnext.courses.domain.Enrollment;
import com.wipro.talentnext.courses.exception.CourseNotFoundException;
import com.wipro.talentnext.courses.exception.DuplicateCourseException;
import com.wipro.talentnext.courses.exception.DuplicateEnrollmentException;
import com.wipro.talentnext.courses.messaging.CourseEventPublisher;
import com.wipro.talentnext.courses.repository.CourseRepository;
import com.wipro.talentnext.courses.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock CourseRepository courses;
    @Mock EnrollmentRepository enrollments;
    @Mock StudentServiceClient studentClient;
    @Mock CourseEventPublisher publisher;
    @InjectMocks CourseService service;

    private CourseRequest courseRequest() { return new CourseRequest("Distributed Systems", "CS204", "Events", 4); }

    @Test
    void createsCourseAndPublishesEvent() {
        when(courses.existsByCourseCodeIgnoreCase("CS204")).thenReturn(false);
        when(courses.save(any(Course.class))).thenAnswer(call -> call.getArgument(0));
        assertThat(service.create(courseRequest()).courseCode()).isEqualTo("CS204");
        verify(publisher).publish(any(Course.class));
    }

    @Test
    void duplicateCourseCodeIsRejected() {
        when(courses.existsByCourseCodeIgnoreCase("CS204")).thenReturn(true);
        assertThatThrownBy(() -> service.create(courseRequest())).isInstanceOf(DuplicateCourseException.class);
        verify(courses, never()).save(any());
    }

    @Test
    void courseLookupReportsMissingId() {
        when(courses.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(404L)).isInstanceOf(CourseNotFoundException.class);
    }

    @Test
    void enrollmentValidatesStudentAndPublishes() {
        Course course = new Course("Distributed Systems", "CS204", "Events", 4);
        when(courses.findById(2L)).thenReturn(Optional.of(course));
        when(enrollments.existsByCourseIdAndStudentId(2L, 15L)).thenReturn(false);
        when(enrollments.save(any(Enrollment.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.enroll(2L, new EnrollmentRequest(15L));
        assertThat(result.studentId()).isEqualTo(15L);
        verify(studentClient).findStudent(15L);
        verify(publisher).publish(any(Enrollment.class));
    }

    @Test
    void duplicateEnrollmentIsRejectedAfterStudentCheck() {
        when(courses.findById(2L)).thenReturn(Optional.of(new Course("Distributed Systems", "CS204", null, 4)));
        when(enrollments.existsByCourseIdAndStudentId(2L, 15L)).thenReturn(true);
        assertThatThrownBy(() -> service.enroll(2L, new EnrollmentRequest(15L)))
                .isInstanceOf(DuplicateEnrollmentException.class);
        verify(enrollments, never()).save(any());
    }
}
