package com.example.employeetesting.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employeetesting.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:employee-integration;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearEmployees() {
        employeeRepository.deleteAll();
    }

    @Test
    void crudRequestsPersistEmployeeChangesAndDeletion() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha Rao", "asha@example.com", "Engineering", 92000, "Developer")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andReturn();

        long id = responseId(createResult);
        assertFalse(employeeRepository.findById(id).isEmpty());
        mockMvc.perform(get("/api/employees")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("asha@example.com"));
        mockMvc.perform(get("/api/employees/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").value(92000));

        mockMvc.perform(put("/api/employees/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha Rao", "asha@example.com", "Platform", 99000, "Senior Developer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Platform"));
        assertEquals(99000, employeeRepository.findById(id).orElseThrow().getSalary().intValue());

        mockMvc.perform(delete("/api/employees/{id}", id)).andExpect(status().isNoContent());
        assertFalse(employeeRepository.findById(id).isPresent());
    }

    @Test
    void searchEndpointsUsePersistedEmployees() throws Exception {
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("Asha Rao", "asha@example.com", "Engineering", 92000, "Developer")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("Ravi Kumar", "ravi@example.com", "Engineering", 78000, "Tester")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("Mira Das", "mira@example.com", "Finance", 97000, "Developer")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/employees/department/engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/employees/designation/DEVELOPER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/employees/salary/above").param("value", "80000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].salary").value(97000));
    }

    @Test
    void validationDuplicateAndNotFoundErrorsHaveExpectedStatuses() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("", "not-an-email", "Engineering", -10, "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        String valid = employeeJson("Asha Rao", "asha@example.com", "Engineering", 92000, "Developer");
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/employees/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void openApiEndpointReturnsProjectMetadata() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Employee Management REST API"));
    }

    private long responseId(MvcResult result) throws Exception {
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    private String employeeJson(String name, String email, String department, int salary, String designation) {
        return """
                {
                  "name":"%s",
                  "email":"%s",
                  "department":"%s",
                  "salary":%d,
                  "designation":"%s"
                }
                """.formatted(name, email, department, salary, designation);
    }
}
