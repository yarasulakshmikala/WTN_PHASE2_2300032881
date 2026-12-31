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
    void crudEndpointsManageDepartmentRecords() throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Engineering","description":"Builds products"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Engineering"));
        long id = repository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/departments")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/departments/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Builds products"));
        mockMvc.perform(put("/api/departments/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Platform","description":"Cloud foundations"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Platform"));
        mockMvc.perform(delete("/api/departments/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/departments/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankDepartmentFields() throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","description":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }
}
