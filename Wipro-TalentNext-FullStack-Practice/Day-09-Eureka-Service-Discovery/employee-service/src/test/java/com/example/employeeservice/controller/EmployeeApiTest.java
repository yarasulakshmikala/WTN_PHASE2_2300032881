package com.example.employeeservice.controller;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentResponse;
import com.example.employeeservice.exception.DepartmentNotFoundException;
import com.example.employeeservice.exception.DepartmentUnavailableException;
import com.example.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EmployeeRepository repository;
    @MockitoBean
    private DepartmentClient departmentClient;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
        reset(departmentClient);
        when(departmentClient.getDepartment(4L))
                .thenReturn(new DepartmentResponse(4L, "Engineering", "Builds products"));
    }

    @Test
    void employeeCrudSearchAndDetailsEndpointsWork() throws Exception {
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeRequest("asha@example.com", 4)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha Rao"));
        long id = repository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/employees")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/employees/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentId").value(4));
        mockMvc.perform(get("/api/employees/department/4")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("asha@example.com"));
        mockMvc.perform(get("/api/employees/{id}/details", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.department.name").value("Engineering"));
        mockMvc.perform(put("/api/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha@example.com","designation":"Senior Developer",
                                 "salary":95000,"departmentId":4}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.designation").value("Senior Developer"));
        mockMvc.perform(delete("/api/employees/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/employees/{id}", id)).andExpect(status().isNotFound());
        verify(departmentClient, times(3)).getDepartment(4L);
    }

    @Test
    void invalidInputAndMissingDepartmentReturnClientErrors() throws Exception {
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"bad-email","designation":"Developer","salary":-10,"departmentId":4}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        when(departmentClient.getDepartment(99L))
                .thenThrow(new DepartmentNotFoundException("Department 99 does not exist."));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeRequest("missing@example.com", 99)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void unavailableDepartmentServiceReturns503() throws Exception {
        when(departmentClient.getDepartment(4L))
                .thenThrow(new DepartmentUnavailableException("No department instance is registered.", null));

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeRequest("unavailable@example.com", 4)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    private String employeeRequest(String email, int departmentId) {
        return """
                {"name":"Asha Rao","email":"%s","designation":"Developer","salary":85000,"departmentId":%d}
                """.formatted(email, departmentId);
    }
}
