package com.example.studentdatajpa.controller;

import com.example.studentdatajpa.dto.PageResponse;
import com.example.studentdatajpa.dto.StudentRequest;
import com.example.studentdatajpa.dto.StudentResponse;
import com.example.studentdatajpa.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Create, find, update, and delete students")
public class StudentController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "email", "department", "marks");
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @Operation(summary = "Create a student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Email already belongs to a student")
    })
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.createStudent(request);
        return ResponseEntity.created(URI.create("/api/students/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Get a page of students")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid page, size, or sort parameters")
    })
    public PageResponse<StudentResponse> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be a supported field: id, name, email, department, marks");
        }
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("direction must be 'asc' or 'desc'");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return studentService.getAllStudents(pageable, sortBy, sortDirection.name().toLowerCase());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one student by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public StudentResponse getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a student's details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "409", description = "Email already belongs to another student")
    })
    public StudentResponse updateStudent(
            @PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.updateStudent(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Find students in a department (case-insensitive)")
    @ApiResponse(responseCode = "200", description = "Matching students returned")
    public List<StudentResponse> findByDepartment(@PathVariable String department) {
        return studentService.findByDepartment(department);
    }

    @GetMapping("/search")
    @Operation(summary = "Find students by part of their name")
    @ApiResponse(responseCode = "200", description = "Matching students returned")
    public List<StudentResponse> findByName(@RequestParam String name) {
        return studentService.findByName(name);
    }

    @GetMapping("/marks/above")
    @Operation(summary = "Find students with marks greater than the supplied value")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching students returned"),
            @ApiResponse(responseCode = "400", description = "Marks threshold must be between 0 and 100")
    })
    public List<StudentResponse> findByMarksGreaterThan(@RequestParam BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("value must be between 0 and 100");
        }
        return studentService.findByMarksGreaterThan(value);
    }
}
