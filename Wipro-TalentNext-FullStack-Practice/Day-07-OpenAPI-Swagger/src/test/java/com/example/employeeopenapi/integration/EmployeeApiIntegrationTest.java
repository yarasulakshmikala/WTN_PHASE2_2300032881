package com.example.employeeopenapi.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.employeeopenapi.entity.Employee;
import com.example.employeeopenapi.repository.EmployeeRepository;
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
                "spring.datasource.url=jdbc:h2:mem:employee-openapi-integration;DB_CLOSE_DELAY=-1",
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
    void createReadUpdateAndDeletePersistThroughTheFullApplication() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha Rao", "asha@example.com", "Engineering", "Developer", 92000)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andReturn();
        long id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/employees").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
        mockMvc.perform(get("/api/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"));
        mockMvc.perform(put("/api/employees/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha Rao", "asha@example.com", "Platform", "Senior Developer", 99000)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Platform"));
        org.junit.jupiter.api.Assertions.assertEquals(
                99000, employeeRepository.findById(id).orElseThrow().getSalary().intValue());

        mockMvc.perform(delete("/api/employees/{id}", id)).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertFalse(employeeRepository.existsById(id));
    }

    @Test
    void searchPaginationAndSortingReturnExpectedData() throws Exception {
        employeeRepository.saveAll(java.util.List.of(
                employee("Asha Rao", "asha@example.com", "Engineering", "Developer", "92000"),
                employee("Mira Das", "mira@example.com", "Engineering", "Developer", "97000"),
                employee("Ravi Kumar", "ravi@example.com", "Finance", "Analyst", "78000")));
        employeeRepository.flush();

        mockMvc.perform(get("/api/employees/department/engineering")
                        .param("page", "0").param("size", "1").param("sortBy", "name").param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Asha Rao"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/api/employees/designation/DEVELOPER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/api/employees/search").param("name", "mIr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Mira Das"));
        mockMvc.perform(get("/api/employees/salary-range").param("min", "78000").param("max", "92000")
                        .param("sortBy", "salary").param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].salary").value(92000));
    }

    @Test
    void invalidInputDuplicateEmailAndMissingIdHaveDocumentedErrorStatuses() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"invalid","department":"","designation":"","salary":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        String valid = employeeJson("Asha", "asha@example.com", "Engineering", "Developer", 92000);
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/employees/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(get("/api/employees").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/employees/salary-range").param("min", "100").param("max", "50"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/employees/salary-range"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request contains a missing or invalid value"));
    }

    @Test
    void openApiJsonDocumentsMetadataSchemasAndResponseCodes() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Employee Management REST API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"))
                .andExpect(jsonPath("$.info.contact.email").value("api-maintainer@example.org"))
                .andExpect(jsonPath("$.info.license.name").value("Educational Use"))
                .andExpect(jsonPath("$.servers[0].url").value("http://localhost:8087"))
                .andExpect(jsonPath("$['paths']['/api/employees'].get.responses['200']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees'].post.responses['201']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees'].post.responses['400']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees'].post.responses['409']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees/{id}'].put.responses['200']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$['paths']['/api/employees'].post.requestBody.content['application/json'].schema.$ref")
                        .value("#/components/schemas/EmployeeRequest"))
                .andExpect(jsonPath("$.components.schemas.EmployeeRequest.properties.email.format").value("email"))
                .andExpect(jsonPath("$.components.schemas.EmployeeRequest.properties.name.maxLength").value(100))
                .andExpect(jsonPath("$.components.schemas.EmployeeRequest.properties.salary.exclusiveMinimum").value(0.0))
                .andExpect(jsonPath("$.components.schemas.EmployeeRequest.required").isArray());
    }

    @Test
    void swaggerUiIsServed() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/html")));
    }

    private Employee employee(String name, String email, String department, String designation, String salary) {
        return new Employee(name, email, department, designation, new java.math.BigDecimal(salary));
    }

    private String employeeJson(String name, String email, String department, String designation, int salary) {
        return """
                {
                  "name":"%s",
                  "email":"%s",
                  "department":"%s",
                  "designation":"%s",
                  "salary":%d
                }
                """.formatted(name, email, department, designation, salary);
    }
}
