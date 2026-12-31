package com.wipro.talentnext.courses.api;

import com.wipro.talentnext.courses.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Create a course")
    public CourseResponse create(@Valid @RequestBody CourseRequest request) { return service.create(request); }
    @GetMapping public List<CourseResponse> all() { return service.all(); }
    @GetMapping("/{id}") public CourseResponse get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @PostMapping("/{id}/enrollments") @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@PathVariable Long id, @Valid @RequestBody EnrollmentRequest request) {
        return service.enroll(id, request);
    }
    @GetMapping("/{id}/enrollments")
    public List<EnrollmentResponse> enrollments(@PathVariable Long id) { return service.enrollments(id); }
}
