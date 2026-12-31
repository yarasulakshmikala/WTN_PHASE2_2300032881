package com.example.employeeservice.controller;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentResponse;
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
        when(departmentClient.getDepartment(7L))
                .thenReturn(new DepartmentResponse(7L, "Engineering", "ENG", "Chennai"));
    }

    @Test
    void employeeCrudAndDepartmentDetailsUseSeparateServiceClient() throws Exception {
        String request = """
                {"name":"Asha Rao","email":"asha@example.com","departmentId":7,
                 "designation":"Developer","salary":85000}
                """;
        String response = mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.departmentId").value(7))
                .andReturn().getResponse().getContentAsString();
        long id = new tools.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/employees")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/employees/department/7")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));
        mockMvc.perform(get("/api/employees/{id}/details", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.department.departmentName").value("Engineering"));
        verify(departmentClient, times(2)).getDepartment(7L);

        mockMvc.perform(put("/api/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha@example.com","departmentId":7,
                                 "designation":"Senior Developer","salary":92000}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.designation").value("Senior Developer"));
        mockMvc.perform(delete("/api/employees/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidEmployeeAndUnknownDepartmentProduceExpectedStatusCodes() throws Exception {
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"not-an-email","departmentId":7,
                                 "designation":"Developer","salary":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        when(departmentClient.getDepartment(55L))
                .thenThrow(new com.example.employeeservice.exception.DepartmentNotFoundException(
                        "Department 55 does not exist."));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"asha@example.com","departmentId":55,
                                 "designation":"Developer","salary":85000}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void unavailableDepartmentServiceProducesServiceUnavailableResponse() throws Exception {
        when(departmentClient.getDepartment(7L))
                .thenThrow(new com.example.employeeservice.exception.DepartmentUnavailableException(
                        "Department Service is unavailable. Try again later.", new RuntimeException("connection refused")));

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"asha@example.com","departmentId":7,
                                 "designation":"Developer","salary":85000}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }
}
