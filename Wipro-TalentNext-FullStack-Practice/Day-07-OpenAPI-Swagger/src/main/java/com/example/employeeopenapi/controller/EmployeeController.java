package com.example.employeeopenapi.controller;

import com.example.employeeopenapi.dto.EmployeeRequest;
import com.example.employeeopenapi.dto.EmployeeResponse;
import com.example.employeeopenapi.dto.PageResponse;
import com.example.employeeopenapi.exception.ApiError;
import com.example.employeeopenapi.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Locale;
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
@RequestMapping("/api/employees")
@Tag(name = "Employees", description = "Create, retrieve, update, delete, and search employee records")
public class EmployeeController {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "department", "designation", "salary");

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(
            summary = "Create an employee",
            description = "Creates a validated employee record and returns its generated ID.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "All employee fields are required.", required = true))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Email already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse created = employeeService.create(request);
        return ResponseEntity.created(URI.create("/api/employees/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(
            summary = "Get a page of employees",
            description = "Returns a zero-based page. The default order is by ID ascending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid page, page size, sort field, or direction",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EmployeeResponse> findAll(
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, from 1 to 100", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field: id, name, email, department, designation, or salary", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = createPageable(page, size, sortBy, direction);
        return employeeService.findAll(pageable, sortBy, normalizedDirection(direction));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an employee by ID", description = "Returns one employee or a 404 error.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found"),
            @ApiResponse(responseCode = "404", description = "Employee ID was not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeeResponse findById(
            @Parameter(name = "id", description = "Employee database ID", required = true, in = ParameterIn.PATH,
                    example = "17")
            @PathVariable Long id) {
        return employeeService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Replace employee details",
            description = "Replaces all employee fields. The email must remain unique.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Complete replacement employee fields.", required = true))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Employee ID was not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Email already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeeResponse update(
            @Parameter(name = "id", description = "Employee database ID", required = true, in = ParameterIn.PATH,
                    example = "17")
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee", description = "Deletes the employee and returns an empty response.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted"),
            @ApiResponse(responseCode = "404", description = "Employee ID was not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(name = "id", description = "Employee database ID", required = true, in = ParameterIn.PATH,
                    example = "17")
            @PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Search by department", description = "Case-insensitive department match with paging and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching employees returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EmployeeResponse> findByDepartment(
            @Parameter(name = "department", description = "Department name", required = true,
                    in = ParameterIn.PATH, example = "Engineering")
            @PathVariable String department,
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size from 1 to 100", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Allowed field to sort by", example = "name")
            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return employeeService.findByDepartment(
                requireText(department, "department"), createPageable(page, size, sortBy, direction),
                sortBy, normalizedDirection(direction));
    }

    @GetMapping("/designation/{designation}")
    @Operation(summary = "Search by designation", description = "Case-insensitive designation match with paging and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching employees returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EmployeeResponse> findByDesignation(
            @Parameter(name = "designation", description = "Job title", required = true,
                    in = ParameterIn.PATH, example = "Developer")
            @PathVariable String designation,
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size from 1 to 100", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Allowed field to sort by", example = "name")
            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return employeeService.findByDesignation(
                requireText(designation, "designation"), createPageable(page, size, sortBy, direction),
                sortBy, normalizedDirection(direction));
    }

    @GetMapping("/search")
    @Operation(summary = "Search by employee name", description = "Case-insensitive partial name search with paging and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching employees returned"),
            @ApiResponse(responseCode = "400", description = "Name, pagination, or sort parameters are invalid",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EmployeeResponse> findByName(
            @Parameter(description = "Nonblank full or partial employee name", required = true, example = "Asha")
            @RequestParam String name,
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size from 1 to 100", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Allowed field to sort by", example = "name")
            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return employeeService.findByName(
                requireText(name, "name"), createPageable(page, size, sortBy, direction),
                sortBy, normalizedDirection(direction));
    }

    @GetMapping("/salary-range")
    @Operation(
            summary = "Search by salary range",
            description = "Finds salaries between the minimum and maximum values, inclusive.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching employees returned"),
            @ApiResponse(responseCode = "400", description = "Salary bounds or pagination parameters are invalid",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EmployeeResponse> findBySalaryRange(
            @Parameter(description = "Minimum salary, inclusive", required = true, example = "50000")
            @RequestParam BigDecimal min,
            @Parameter(description = "Maximum salary, inclusive", required = true, example = "100000")
            @RequestParam BigDecimal max,
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size from 1 to 100", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Allowed field to sort by", example = "salary")
            @RequestParam(defaultValue = "salary") String sortBy,
            @Parameter(description = "asc or desc", example = "desc")
            @RequestParam(defaultValue = "desc") String direction) {
        if (min.signum() < 0 || max.signum() < 0 || min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Salary range must be nonnegative and min must not exceed max");
        }
        return employeeService.findBySalaryRange(
                min, max, createPageable(page, size, sortBy, direction), sortBy, normalizedDirection(direction));
    }

    private Pageable createPageable(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be one of: id, name, email, department, designation, salary");
        }
        String normalized = normalizedDirection(direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(normalized);
        return PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
    }

    private String normalizedDirection(String direction) {
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException("direction must be 'asc' or 'desc'");
        }
        return direction.toLowerCase(Locale.ROOT);
    }

    private String requireText(String value, String parameterName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " must not be blank");
        }
        return value;
    }
}
