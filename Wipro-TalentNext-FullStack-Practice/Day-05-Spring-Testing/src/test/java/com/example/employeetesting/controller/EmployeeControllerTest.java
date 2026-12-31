package com.example.employeetesting.controller;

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

import com.example.employeetesting.dto.EmployeeRequest;
import com.example.employeetesting.dto.EmployeeResponse;
import com.example.employeetesting.exception.DuplicateEmailException;
import com.example.employeetesting.exception.EmployeeNotFoundException;
import com.example.employeetesting.exception.GlobalExceptionHandler;
import com.example.employeetesting.service.EmployeeService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
                7L, "Asha Rao", "asha@example.com", "Engineering", new BigDecimal("92000"), "Developer");
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new EmployeeController(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void postReturns201LocationAndExpectedJsonFields() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class))).thenReturn(employee);

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/employees/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.salary").value(92000))
                .andExpect(jsonPath("$.designation").value("Developer"));
    }

    @Test
    void getAllReturns200() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of(employee));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));
    }

    @Test
    void getByIdReturns200AndEmployeeFields() throws Exception {
        when(employeeService.findById(7L)).thenReturn(employee);

        mockMvc.perform(get("/api/employees/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.designation").value("Developer"));
    }

    @Test
    void putReturns200WithUpdatedEmployee() throws Exception {
        EmployeeResponse updated = new EmployeeResponse(
                7L, "Asha Rao", "asha@example.com", "Platform", new BigDecimal("99000"), "Senior Developer");
        when(employeeService.update(org.mockito.ArgumentMatchers.eq(7L), any(EmployeeRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/employees/7").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Platform"))
                .andExpect(jsonPath("$.salary").value(99000))
                .andExpect(jsonPath("$.designation").value("Senior Developer"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/employees/7")).andExpect(status().isNoContent());
    }

    @Test
    void invalidRequestReturns400AndFieldErrors() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"invalid","department":"Engineering","salary":-1,"designation":""}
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
                .andExpect(jsonPath("$.message").value("Employee with id 404 was not found"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class)))
                .thenThrow(new DuplicateEmailException("asha@example.com"));

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void searchRoutesReturn200() throws Exception {
        when(employeeService.findByDepartment("Engineering")).thenReturn(List.of(employee));
        when(employeeService.findByDesignation("Developer")).thenReturn(List.of(employee));
        when(employeeService.findEarningAbove(new BigDecimal("80000"))).thenReturn(List.of(employee));

        mockMvc.perform(get("/api/employees/department/Engineering")).andExpect(status().isOk());
        mockMvc.perform(get("/api/employees/designation/Developer")).andExpect(status().isOk());
        mockMvc.perform(get("/api/employees/salary/above").param("value", "80000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].salary").value(92000));
    }

    private String validJson() {
        return """
                {
                  "name":"Asha Rao",
                  "email":"asha@example.com",
                  "department":"Engineering",
                  "salary":92000,
                  "designation":"Developer"
                }
                """;
    }
}
