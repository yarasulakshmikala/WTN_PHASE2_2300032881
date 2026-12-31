package com.example.employeeservice.controller;

import com.example.employeeservice.dto.EmployeeDetailsResponse;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.dto.EmployeeResponse;
import com.example.employeeservice.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees", description = "Employee CRUD and department-aware lookup.")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create employee", description = "Checks departmentId through Eureka before saving.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Employee created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Department does not exist"),
            @ApiResponse(responseCode = "503", description = "Department Service is unavailable")})
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Get all employees")
    public List<EmployeeResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    @ApiResponse(responseCode = "404", description = "Employee not found")
    public EmployeeResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Employee or department not found"),
            @ApiResponse(responseCode = "503", description = "Department Service is unavailable")})
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an employee")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Search employees by department ID")
    public List<EmployeeResponse> findByDepartment(@PathVariable Long departmentId) {
        return service.findByDepartmentId(departmentId);
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "Get employee with department details",
            description = "Uses Eureka discovery and Spring Cloud LoadBalancer to call Department Service.")
    @ApiResponses({@ApiResponse(responseCode = "404", description = "Employee or department not found"),
            @ApiResponse(responseCode = "503", description = "Department Service has no available instance")})
    public EmployeeDetailsResponse findDetails(@PathVariable Long id) {
        return service.findDetails(id);
    }
}
