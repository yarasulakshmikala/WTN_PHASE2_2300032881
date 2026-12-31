package com.example.employeeopenapi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employeeopenapi.dto.EmployeeRequest;
import com.example.employeeopenapi.dto.EmployeeResponse;
import com.example.employeeopenapi.dto.PageResponse;
import com.example.employeeopenapi.exception.DuplicateEmailException;
import com.example.employeeopenapi.exception.EmployeeNotFoundException;
import com.example.employeeopenapi.exception.GlobalExceptionHandler;
import com.example.employeeopenapi.service.EmployeeService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class EmployeeControllerTest {

    private EmployeeService employeeService;
    private MockMvc mockMvc;
    private EmployeeResponse employee;

    @BeforeEach
    void setUp() {
        employeeService = mock(EmployeeService.class);
        employee = new EmployeeResponse(
                7L, "Asha Rao", "asha@example.com", "Engineering", "Developer", new BigDecimal("92000"));
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new EmployeeController(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void postReturns201LocationAndEmployeeJson() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class))).thenReturn(employee);

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/employees/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.salary").value(92000));
    }

    @Test
    void getAllReturnsPageResponse() throws Exception {
        when(employeeService.findAll(any(), any(), any())).thenReturn(pageResponse());

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Asha Rao"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getByIdReturnsEmployee() throws Exception {
        when(employeeService.findById(7L)).thenReturn(employee);

        mockMvc.perform(get("/api/employees/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.designation").value("Developer"));
    }

    @Test
    void putReturnsUpdatedEmployee() throws Exception {
        when(employeeService.update(org.mockito.ArgumentMatchers.eq(7L), any(EmployeeRequest.class)))
                .thenReturn(new EmployeeResponse(
                        7L, "Asha Rao", "asha@example.com", "Platform", "Senior Developer", new BigDecimal("99000")));

        mockMvc.perform(put("/api/employees/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Platform"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/employees/7")).andExpect(status().isNoContent());
    }

    @Test
    void validationFailureReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"bad-email","department":"","designation":"","salary":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.salary").exists());
    }

    @Test
    void missingEmployeeReturns404() throws Exception {
        when(employeeService.findById(404L)).thenThrow(new EmployeeNotFoundException(404L));

        mockMvc.perform(get("/api/employees/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class)))
                .thenThrow(new DuplicateEmailException("asha@example.com"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void invalidPaginationAndSalaryRangeReturn400() throws Exception {
        mockMvc.perform(get("/api/employees").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("page must be zero or greater"));
        mockMvc.perform(get("/api/employees/salary-range").param("min", "100").param("max", "50"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void allSearchRoutesReturnPagedResults() throws Exception {
        when(employeeService.findByDepartment(any(), any(), any(), any())).thenReturn(pageResponse());
        when(employeeService.findByDesignation(any(), any(), any(), any())).thenReturn(pageResponse());
        when(employeeService.findByName(any(), any(), any(), any())).thenReturn(pageResponse());
        when(employeeService.findBySalaryRange(any(), any(), any(), any(), any())).thenReturn(pageResponse());

        mockMvc.perform(get("/api/employees/department/Engineering")).andExpect(status().isOk());
        mockMvc.perform(get("/api/employees/designation/Developer")).andExpect(status().isOk());
        mockMvc.perform(get("/api/employees/search").param("name", "Asha")).andExpect(status().isOk());
        mockMvc.perform(get("/api/employees/salary-range").param("min", "50000").param("max", "100000"))
                .andExpect(status().isOk());
    }

    private PageResponse<EmployeeResponse> pageResponse() {
        return new PageResponse<>(List.of(employee), 0, 10, 1, 1, true, true, "id", "asc");
    }

    private String validJson() {
        return """
                {
                  "name":"Asha Rao",
                  "email":"asha@example.com",
                  "department":"Engineering",
                  "designation":"Developer",
                  "salary":92000
                }
                """;
    }
}
