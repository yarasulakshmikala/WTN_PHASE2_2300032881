package com.example.departmentservice.controller;

import com.example.departmentservice.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DepartmentApiTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DepartmentRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void crudEndpointsCreateReadUpdateAndDeleteDepartment() throws Exception {
        String request = """
                {"departmentName":"Engineering","departmentCode":"ENG","location":"Chennai"}
                """;
        String response = mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.departmentName").value("Engineering"))
                .andReturn().getResponse().getContentAsString();
        long id = new tools.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/departments")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(put("/api/departments/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"departmentName":"Platform","departmentCode":"PLT","location":"Pune"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.departmentName").value("Platform"));
        mockMvc.perform(delete("/api/departments/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/departments/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidDepartmentRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"departmentName":"","departmentCode":"ENG","location":"Chennai"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.departmentName").exists());
    }
}
