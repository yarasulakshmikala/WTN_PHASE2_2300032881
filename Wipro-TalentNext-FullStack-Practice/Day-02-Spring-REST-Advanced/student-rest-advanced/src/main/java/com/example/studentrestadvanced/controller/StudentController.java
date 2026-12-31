package com.example.studentrestadvanced.controller;

import com.example.studentrestadvanced.dto.PageResponse;
import com.example.studentrestadvanced.dto.StudentDTO;
import com.example.studentrestadvanced.exception.InvalidRequestException;
import com.example.studentrestadvanced.service.StudentService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Create, retrieve, update, search, and delete student records")
public class StudentController {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORT_FIELDS = Set.of("studentName", "marks", "studentId");

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List students", description = "Returns a page of students with a whitelist of sortable fields.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid paging or sorting parameter")
    })
    public ResponseEntity<PageResponse<StudentDTO>> getStudents(
            @Parameter(description = "Zero-based page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, from 1 to 100") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "One of studentName, marks, studentId") @RequestParam(defaultValue = "studentId") String sortBy,
            @Parameter(description = "asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        if (page < 0) {
            throw new InvalidRequestException("Page number cannot be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new InvalidRequestException("sortBy must be one of: studentName, marks, studentId");
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return ResponseEntity.ok(studentService.getStudents(
                pageable, sortBy, sortDirection.name().toLowerCase()));
    }

    @GetMapping("/{studentId}")
    @Operation(summary = "Get student by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student returned"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found")
    })
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentService.getStudentById(studentId));
    }

    @PostMapping
    @Operation(summary = "Create student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Student data failed validation"),
            @ApiResponse(responseCode = "409", description = "Email conflicts with an existing student")
    })
    public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        StudentDTO createdStudent = studentService.createStudent(studentDTO);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{studentId}")
                .buildAndExpand(createdStudent.getStudentId())
                .toUri()).body(createdStudent);
    }

    @PutMapping("/{studentId}")
    @Operation(summary = "Update student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Student data failed validation"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found"),
            @ApiResponse(responseCode = "409", description = "Email conflicts with an existing student")
    })
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long studentId, @Valid @RequestBody StudentDTO studentDTO) {
        return ResponseEntity.ok(studentService.updateStudent(studentId, studentDTO));
    }

    @DeleteMapping("/{studentId}")
    @Operation(summary = "Delete student")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found")
    })
    public ResponseEntity<Void> deleteStudent(@PathVariable Long studentId) {
        studentService.deleteStudent(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search students by partial name")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching students returned"),
            @ApiResponse(responseCode = "400", description = "Name is missing or blank")
    })
    public ResponseEntity<List<StudentDTO>> searchStudents(
            @RequestParam String name) {
        if (name.isBlank()) {
            throw new InvalidRequestException("Search name cannot be blank");
        }
        return ResponseEntity.ok(studentService.searchByName(name.trim()));
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Filter students by department")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching students returned"),
            @ApiResponse(responseCode = "400", description = "Department is blank")
    })
    public ResponseEntity<List<StudentDTO>> findByDepartment(@PathVariable String department) {
        if (department.isBlank()) {
            throw new InvalidRequestException("Department cannot be blank");
        }
        return ResponseEntity.ok(studentService.findByDepartment(department.trim()));
    }

    @GetMapping("/marks")
    @Operation(summary = "Filter students by inclusive marks range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching students returned"),
            @ApiResponse(responseCode = "400", description = "Marks range is invalid")
    })
    public ResponseEntity<List<StudentDTO>> findByMarksRange(
            @RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        validateMarks(min, "min");
        validateMarks(max, "max");
        if (min.compareTo(max) > 0) {
            throw new InvalidRequestException("min cannot be greater than max");
        }
        return ResponseEntity.ok(studentService.findByMarksRange(min, max));
    }

    @GetMapping("/marks/above")
    @Operation(summary = "Find students at or above a marks threshold")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching students returned"),
            @ApiResponse(responseCode = "400", description = "Marks threshold is invalid")
    })
    public ResponseEntity<List<StudentDTO>> findWithMarksAtLeast(@RequestParam BigDecimal value) {
        validateMarks(value, "value");
        return ResponseEntity.ok(studentService.findWithMarksAtLeast(value));
    }

    private void validateMarks(BigDecimal marks, String parameterName) {
        if (marks.compareTo(BigDecimal.ZERO) < 0 || marks.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new InvalidRequestException(parameterName + " must be between 0 and 100");
        }
    }
}
