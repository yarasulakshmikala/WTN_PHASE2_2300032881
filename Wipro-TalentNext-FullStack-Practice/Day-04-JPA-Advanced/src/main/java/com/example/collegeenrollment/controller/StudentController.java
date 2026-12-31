package com.example.collegeenrollment.controller;

import com.example.collegeenrollment.dto.CourseResponse;
import com.example.collegeenrollment.dto.StudentProfileRequest;
import com.example.collegeenrollment.dto.StudentProfileResponse;
import com.example.collegeenrollment.dto.StudentRequest;
import com.example.collegeenrollment.dto.StudentResponse;
import com.example.collegeenrollment.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @Operation(summary = "Create a student, optionally including a profile")
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.create(request);
        return ResponseEntity.created(URI.create("/api/students/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "List students with department and profile details")
    public List<StudentResponse> findAll() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student details with department and profile")
    public StudentResponse findById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student; an omitted profile is left unchanged")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student and its owned profile and enrollment rows")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/profile")
    @Operation(summary = "Get a student's profile")
    public StudentProfileResponse findProfile(@PathVariable Long id) {
        return studentService.findProfile(id);
    }

    @PutMapping("/{id}/profile")
    @Operation(summary = "Create or update a student's profile")
    public StudentProfileResponse saveProfile(
            @PathVariable Long id, @Valid @RequestBody StudentProfileRequest request) {
        return studentService.saveProfile(id, request);
    }

    @DeleteMapping("/{id}/profile")
    @Operation(summary = "Remove a student's profile")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        studentService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/courses/{courseId}")
    @Operation(summary = "Enroll a student in a course")
    public ResponseEntity<Void> enroll(@PathVariable Long id, @PathVariable Long courseId) {
        studentService.enroll(id, courseId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/courses/{courseId}")
    @Operation(summary = "Remove a student's course enrollment")
    public ResponseEntity<Void> removeEnrollment(@PathVariable Long id, @PathVariable Long courseId) {
        studentService.removeEnrollment(id, courseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/courses")
    @Operation(summary = "List courses for a student")
    public List<CourseResponse> findCourses(@PathVariable Long id) {
        return studentService.findCourses(id);
    }
}
