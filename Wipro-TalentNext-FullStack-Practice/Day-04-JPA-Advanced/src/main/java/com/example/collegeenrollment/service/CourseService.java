package com.example.collegeenrollment.service;

import com.example.collegeenrollment.dto.CourseRequest;
import com.example.collegeenrollment.dto.CourseResponse;
import com.example.collegeenrollment.dto.StudentResponse;
import com.example.collegeenrollment.entity.Course;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.exception.ResourceNotFoundException;
import com.example.collegeenrollment.repository.CourseRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;

    public CourseService(
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            StudentService studentService) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.studentService = studentService;
    }

    public CourseResponse create(CourseRequest request) {
        ensureCodeAvailable(request.courseCode(), null);
        Course course = new Course(request.courseName(), request.courseCode(), request.credits());
        return toResponse(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courseRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return toResponse(getCourse(id));
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = getCourse(id);
        ensureCodeAvailable(request.courseCode(), id);
        course.setCourseName(request.courseName());
        course.setCourseCode(request.courseCode());
        course.setCredits(request.credits());
        return toResponse(courseRepository.save(course));
    }

    public void delete(Long id) {
        courseRepository.delete(getCourse(id));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findStudents(Long courseId) {
        getCourse(courseId);
        return studentRepository.findByCourses_Id(courseId).stream()
                .map(studentService::toResponse)
                .toList();
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course " + id + " was not found"));
    }

    private void ensureCodeAvailable(String code, Long currentId) {
        boolean used = currentId == null
                ? courseRepository.existsByCourseCodeIgnoreCase(code)
                : courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, currentId);
        if (used) {
            throw new DuplicateResourceException("Course code '" + code + "' is already in use");
        }
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(course.getId(), course.getCourseName(), course.getCourseCode(), course.getCredits());
    }
}
