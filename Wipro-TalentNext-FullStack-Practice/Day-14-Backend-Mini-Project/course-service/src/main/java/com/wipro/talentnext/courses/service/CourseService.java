package com.wipro.talentnext.courses.service;

import com.wipro.talentnext.courses.api.*;
import com.wipro.talentnext.courses.client.StudentServiceClient;
import com.wipro.talentnext.courses.domain.Course;
import com.wipro.talentnext.courses.domain.Enrollment;
import com.wipro.talentnext.courses.exception.*;
import com.wipro.talentnext.courses.messaging.CourseEventPublisher;
import com.wipro.talentnext.courses.repository.CourseRepository;
import com.wipro.talentnext.courses.repository.EnrollmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final StudentServiceClient studentClient;
    private final CourseEventPublisher eventPublisher;

    public CourseService(CourseRepository courses, EnrollmentRepository enrollments,
                         StudentServiceClient studentClient, CourseEventPublisher eventPublisher) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.studentClient = studentClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        if (courses.existsByCourseCodeIgnoreCase(request.courseCode())) throw new DuplicateCourseException(request.courseCode());
        Course saved = courses.save(new Course(request.courseName().trim(), request.courseCode().trim(),
                request.description(), request.credits()));
        eventPublisher.publish(saved);
        return CourseResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> all() {
        return courses.findAll().stream().map(CourseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse get(Long id) { return CourseResponse.from(find(id)); }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = find(id);
        if (courses.existsByCourseCodeIgnoreCaseAndIdNot(request.courseCode(), id)) {
            throw new DuplicateCourseException(request.courseCode());
        }
        course.update(request.courseName().trim(), request.courseCode().trim(), request.description(), request.credits());
        try {
            return CourseResponse.from(courses.save(course));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateCourseException(request.courseCode());
        }
    }

    @Transactional
    public void delete(Long id) { courses.delete(find(id)); }

    @Transactional
    public EnrollmentResponse enroll(Long courseId, EnrollmentRequest request) {
        Course course = find(courseId);
        studentClient.findStudent(request.studentId());
        if (enrollments.existsByCourseIdAndStudentId(courseId, request.studentId())) {
            throw new DuplicateEnrollmentException(courseId, request.studentId());
        }
        Enrollment enrollment = enrollments.save(new Enrollment(course, request.studentId()));
        eventPublisher.publish(enrollment);
        return EnrollmentResponse.from(enrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> enrollments(Long courseId) {
        find(courseId);
        return enrollments.findByCourseIdOrderByEnrolledAt(courseId).stream().map(EnrollmentResponse::from).toList();
    }

    private Course find(Long id) { return courses.findById(id).orElseThrow(() -> new CourseNotFoundException(id)); }
}
