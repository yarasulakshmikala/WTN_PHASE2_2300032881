package com.wipro.talentnext.marks.api;

import com.wipro.talentnext.marks.service.MarksService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/marks")
@Tag(name = "Marks")
public class MarksController {
    private final MarksService service;
    public MarksController(MarksService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Record marks")
    public MarkResponse create(@Valid @RequestBody MarksRequest request) { return service.create(request); }
    @GetMapping("/student/{studentId}")
    public List<MarkResponse> byStudent(@PathVariable Long studentId) { return service.byStudent(studentId); }
    @GetMapping("/course/{courseId}")
    public List<MarkResponse> byCourse(@PathVariable Long courseId) { return service.byCourse(courseId); }
    @GetMapping("/student/{studentId}/summary")
    public MarksSummary summary(@PathVariable Long studentId) { return service.summary(studentId); }
    @PutMapping("/{id}")
    public MarkResponse update(@PathVariable Long id, @Valid @RequestBody MarksRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
