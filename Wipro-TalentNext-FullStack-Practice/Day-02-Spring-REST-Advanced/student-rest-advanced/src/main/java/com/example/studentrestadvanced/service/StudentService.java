package com.example.studentrestadvanced.service;

import com.example.studentrestadvanced.dto.PageResponse;
import com.example.studentrestadvanced.dto.StudentDTO;
import com.example.studentrestadvanced.exception.StudentNotFoundException;
import com.example.studentrestadvanced.model.Student;
import com.example.studentrestadvanced.repository.StudentRepository;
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
    public PageResponse<StudentDTO> getStudents(Pageable pageable, String sortBy, String direction) {
        Page<Student> students = studentRepository.findAll(pageable);
        List<StudentDTO> content = students.getContent().stream().map(this::toDto).toList();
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
    public StudentDTO getStudentById(Long studentId) {
        return toDto(findStudent(studentId));
    }

    public StudentDTO createStudent(StudentDTO studentDTO) {
        Student student = toEntity(studentDTO);
        student.setStudentId(null);
        return toDto(studentRepository.save(student));
    }

    public StudentDTO updateStudent(Long studentId, StudentDTO studentDTO) {
        Student student = findStudent(studentId);
        student.setStudentName(studentDTO.getStudentName());
        student.setDepartment(studentDTO.getDepartment());
        student.setEmail(studentDTO.getEmail());
        student.setMarks(studentDTO.getMarks());
        return toDto(studentRepository.save(student));
    }

    public void deleteStudent(Long studentId) {
        Student student = findStudent(studentId);
        studentRepository.delete(student);
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> searchByName(String name) {
        return studentRepository.searchByName(name).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> findByDepartment(String department) {
        return studentRepository.findByDepartment(department).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> findByMarksRange(BigDecimal minimum, BigDecimal maximum) {
        return studentRepository.findByMarksRange(minimum, maximum).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> findWithMarksAtLeast(BigDecimal minimum) {
        return studentRepository.findWithMarksAtLeast(minimum).stream().map(this::toDto).toList();
    }

    private Student findStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    private StudentDTO toDto(Student student) {
        return new StudentDTO(
                student.getStudentId(),
                student.getStudentName(),
                student.getDepartment(),
                student.getEmail(),
                student.getMarks());
    }

    private Student toEntity(StudentDTO studentDTO) {
        return new Student(
                studentDTO.getStudentId(),
                studentDTO.getStudentName(),
                studentDTO.getDepartment(),
                studentDTO.getEmail(),
                studentDTO.getMarks());
    }
}
