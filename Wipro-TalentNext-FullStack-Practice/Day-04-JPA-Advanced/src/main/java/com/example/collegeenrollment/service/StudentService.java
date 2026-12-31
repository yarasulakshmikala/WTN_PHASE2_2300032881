package com.example.collegeenrollment.service;

import com.example.collegeenrollment.dto.CourseResponse;
import com.example.collegeenrollment.dto.DepartmentResponse;
import com.example.collegeenrollment.dto.StudentProfileRequest;
import com.example.collegeenrollment.dto.StudentProfileResponse;
import com.example.collegeenrollment.dto.StudentRequest;
import com.example.collegeenrollment.dto.StudentResponse;
import com.example.collegeenrollment.entity.Course;
import com.example.collegeenrollment.entity.Department;
import com.example.collegeenrollment.entity.Student;
import com.example.collegeenrollment.entity.StudentProfile;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.exception.ResourceNotFoundException;
import com.example.collegeenrollment.repository.CourseRepository;
import com.example.collegeenrollment.repository.DepartmentRepository;
import com.example.collegeenrollment.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    public StudentResponse create(StudentRequest request) {
        ensureEmailAvailable(request.email(), null);
        Department department = getDepartment(request.departmentId());
        Student student = new Student(request.name(), request.email(), department);
        if (request.profile() != null) {
            student.setProfile(toProfile(request.profile()));
        }
        return toResponse(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getStudent(id);
        ensureEmailAvailable(request.email(), id);
        student.setName(request.name());
        student.setEmail(request.email());
        student.setDepartment(getDepartment(request.departmentId()));
        if (request.profile() != null) {
            updateProfile(student, request.profile());
        }
        return toResponse(studentRepository.save(student));
    }

    public void delete(Long id) {
        studentRepository.delete(getStudent(id));
    }

    public StudentProfileResponse saveProfile(Long studentId, StudentProfileRequest request) {
        Student student = getStudent(studentId);
        updateProfile(student, request);
        studentRepository.save(student);
        return toProfileResponse(student.getProfile());
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse findProfile(Long studentId) {
        Student student = getStudent(studentId);
        if (student.getProfile() == null) {
            throw new ResourceNotFoundException("Student " + studentId + " does not have a profile");
        }
        return toProfileResponse(student.getProfile());
    }

    public void deleteProfile(Long studentId) {
        Student student = getStudent(studentId);
        if (student.getProfile() == null) {
            throw new ResourceNotFoundException("Student " + studentId + " does not have a profile");
        }
        student.setProfile(null);
        studentRepository.save(student);
    }

    public void enroll(Long studentId, Long courseId) {
        Student student = getStudent(studentId);
        Course course = getCourse(courseId);
        student.enrollIn(course);
        studentRepository.save(student);
    }

    public void removeEnrollment(Long studentId, Long courseId) {
        Student student = getStudent(studentId);
        Course course = getCourse(courseId);
        student.removeCourse(course);
        studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findCourses(Long studentId) {
        Student student = getStudent(studentId);
        return student.getCourses().stream().map(this::toCourseResponse).toList();
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + id + " was not found"));
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + id + " was not found"));
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course " + id + " was not found"));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        boolean used = currentId == null
                ? studentRepository.existsByEmailIgnoreCase(email)
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(email, currentId);
        if (used) {
            throw new DuplicateResourceException("Student email '" + email + "' is already in use");
        }
    }

    private void updateProfile(Student student, StudentProfileRequest request) {
        StudentProfile profile = student.getProfile();
        if (profile == null) {
            student.setProfile(toProfile(request));
            return;
        }
        profile.setPhoneNumber(request.phoneNumber());
        profile.setAddress(request.address());
        profile.setDateOfBirth(request.dateOfBirth());
    }

    private StudentProfile toProfile(StudentProfileRequest request) {
        return new StudentProfile(request.phoneNumber(), request.address(), request.dateOfBirth());
    }

    StudentResponse toResponse(Student student) {
        Department department = student.getDepartment();
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                new DepartmentResponse(department.getId(), department.getName(), department.getCode()),
                student.getProfile() == null ? null : toProfileResponse(student.getProfile()));
    }

    private StudentProfileResponse toProfileResponse(StudentProfile profile) {
        return new StudentProfileResponse(
                profile.getId(), profile.getPhoneNumber(), profile.getAddress(), profile.getDateOfBirth());
    }

    private CourseResponse toCourseResponse(Course course) {
        return new CourseResponse(course.getId(), course.getCourseName(), course.getCourseCode(), course.getCredits());
    }
}
