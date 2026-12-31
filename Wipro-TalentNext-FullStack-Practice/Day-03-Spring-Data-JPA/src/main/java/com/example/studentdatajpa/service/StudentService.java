package com.example.studentdatajpa.service;

import com.example.studentdatajpa.dto.PageResponse;
import com.example.studentdatajpa.dto.StudentRequest;
import com.example.studentdatajpa.dto.StudentResponse;
import com.example.studentdatajpa.entity.Student;
import com.example.studentdatajpa.exception.DuplicateEmailException;
import com.example.studentdatajpa.exception.StudentNotFoundException;
import com.example.studentdatajpa.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getAllStudents(Pageable pageable, String sortBy, String direction) {
        Page<Student> students = studentRepository.findAll(pageable);
        List<StudentResponse> content = students.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(
                content,
                students.getNumber(),
                students.getSize(),
                students.getTotalElements(),
                students.getTotalPages(),
                students.isFirst(),
                students.isLast(),
                sortBy,
                direction);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findStudent(id));
    }

    public StudentResponse createStudent(StudentRequest request) {
        ensureEmailAvailable(request.email(), null);
        Student student = new Student(request.name(), request.email(), request.department(), request.marks());
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);
        ensureEmailAvailable(request.email(), id);
        student.setName(request.name());
        student.setEmail(request.email());
        student.setDepartment(request.department());
        student.setMarks(request.marks());
        return toResponse(studentRepository.save(student));
    }

    public void deleteStudent(Long id) {
        studentRepository.delete(findStudent(id));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findByDepartment(String department) {
        return studentRepository.findByDepartmentIgnoreCase(department).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findByName(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findByMarksGreaterThan(BigDecimal marks) {
        return studentRepository.findByMarksGreaterThan(marks).stream().map(this::toResponse).toList();
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentStudentId) {
        boolean alreadyUsed = currentStudentId == null
                ? studentRepository.existsByEmailIgnoreCase(email)
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(email, currentStudentId);
        if (alreadyUsed) {
            throw new DuplicateEmailException(email);
        }
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(), student.getName(), student.getEmail(), student.getDepartment(), student.getMarks());
    }
}
