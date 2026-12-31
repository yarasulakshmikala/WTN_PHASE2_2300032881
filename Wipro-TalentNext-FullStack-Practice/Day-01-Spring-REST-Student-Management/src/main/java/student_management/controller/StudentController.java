
package student_management.controller;

import student_management.dto.StudentDTO;
import student_management.service.StudentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import java.util.List;

@Tag(name = "Student Management API", description = "APIs to manage student records")
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    // Get all students
    @Operation(
            summary = "Get all students",
            description = "Retrieve the list of all registered students"
    )
    @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    @GetMapping
    public List<StudentDTO> getAllStudents() {
        return studentService.getAllStudents();
    }

    // Get student by ID
    @Operation(
            summary = "Get student by ID",
            description = "Retrieve a student using their unique ID"
    )
    @ApiResponse(responseCode = "200", description = "Student retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(
            @PathVariable Long id) {

        StudentDTO student = studentService.getStudentById(id);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(student);
    }

    // Add student
@Operation(
        summary = "Add a new student",
        description = "Create a student record using the provided student details"
)
@ApiResponse(responseCode = "201", description = "Student created successfully")
@ApiResponse(responseCode = "400", description = "Invalid student details")
@PostMapping
public ResponseEntity<StudentDTO> addStudent(
        @Valid @RequestBody StudentDTO dto) {

    StudentDTO savedStudent = studentService.addStudent(dto);

    return ResponseEntity.status(201).body(savedStudent);
}
    // Update student
    @Operation(
            summary = "Update student",
            description = "Update the details of an existing student using their ID"
    )
    @ApiResponse(responseCode = "200", description = "Student updated successfully")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @ApiResponse(responseCode = "400", description = "Invalid student details")
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDTO dto) {

        StudentDTO updatedStudent =
                studentService.updateStudent(id, dto);

        if (updatedStudent == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedStudent);
    }

    // Delete student
    @Operation(
            summary = "Delete student",
            description = "Delete a student record using their unique ID"
    )
    @ApiResponse(responseCode = "204", description = "Student deleted successfully")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

        boolean deleted = studentService.deleteStudent(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
