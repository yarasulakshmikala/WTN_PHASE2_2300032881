package com.example.secureemployeeapi.integration;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.secureemployeeapi.entity.Employee;
import com.example.secureemployeeapi.entity.UserAccount;
import com.example.secureemployeeapi.entity.UserRole;
import com.example.secureemployeeapi.repository.EmployeeRepository;
import com.example.secureemployeeapi.repository.UserRepository;
import com.example.secureemployeeapi.security.JwtService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:secure-employee-integration;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
                "app.jwt.expiration-ms=900000"
        })
@AutoConfigureMockMvc
class SecurityApiIntegrationTest {

    private static final String TEST_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final String USER_PASSWORD = "UserPass123!";
    private static final String ADMIN_PASSWORD = "AdminPass123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        employeeRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registrationIsPublicHashesPasswordAndLoginReturnsJwt() throws Exception {
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("asha", "asha@example.com", USER_PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        UserAccount saved = userRepository.findByUsernameIgnoreCase("asha").orElseThrow();
        assertNotEquals(USER_PASSWORD, saved.getPasswordHash());
        assertTrue(passwordEncoder.matches(USER_PASSWORD, saved.getPasswordHash()));
        assertTrue(saved.getCreatedAt() != null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("asha", USER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.token").isNotEmpty());
        assertTrue(registerResult.getResponse().getContentAsString().contains("asha@example.com"));
    }

    @Test
    void userCanReadEmployeeButCannotListAllOrChangeRecords() throws Exception {
        Employee employee = employeeRepository.save(
                employee("Asha", "asha.employee@example.com", "Engineering", "90000", "Developer"));
        long employeeId = employee.getId();
        String userToken = registerAndLogin("reader", "reader@example.com", USER_PASSWORD);
        String authorization = "Bearer " + userToken;

        mockMvc.perform(get("/api/employees/{id}", employeeId).header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha"));
        mockMvc.perform(get("/api/employees/department/Engineering").header("Authorization", authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/employees").header("Authorization", authorization))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("New", "new@example.com", "IT", 80000, "Engineer")))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/employees/{id}", employeeId)
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha", "asha.employee@example.com", "IT", 90000, "Developer")))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/employees/{id}", employeeId).header("Authorization", authorization))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateListUpdateSearchAndDeleteEmployees() throws Exception {
        userRepository.save(new UserAccount(
                "admin", "admin@example.com", passwordEncoder.encode(ADMIN_PASSWORD), UserRole.ADMIN));
        String adminToken = login("admin", ADMIN_PASSWORD);
        String authorization = "Bearer " + adminToken;

        MvcResult createResult = mockMvc.perform(post("/api/employees")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha", "asha.employee@example.com", "Engineering", 90000, "Developer")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha"))
                .andReturn();
        long employeeId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/employees").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/employees/designation/Developer").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(put("/api/employees/{id}", employeeId)
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("Asha", "asha.employee@example.com", "Platform", 99000, "Senior Developer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Platform"));
        mockMvc.perform(delete("/api/employees/{id}", employeeId).header("Authorization", authorization))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsMissingInvalidAndExpiredTokensWith401() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"));
        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer not.a.jwt"))
                .andExpect(status().isUnauthorized());

        Clock oldClock = Clock.fixed(Instant.parse("2020-01-01T00:00:00Z"), ZoneOffset.UTC);
        String expiredToken = new JwtService(TEST_SECRET, 60_000, oldClock).generateToken("nobody");
        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateAccountsAndInvalidCredentialsReturnConflictAndUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("asha", "asha@example.com", USER_PASSWORD)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("asha", "other@example.com", USER_PASSWORD)))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("other", "asha@example.com", USER_PASSWORD)))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("asha", "incorrect")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void swaggerDocumentationIsPublicAndDeclaresBearerScheme() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    private String registerAndLogin(String username, String email, String password) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson(username, email, password))).andExpect(status().isCreated());
        return login(username, password);
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(username, password)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("token").asString();
    }

    private String registerJson(String username, String email, String password) {
        return """
                {"username":"%s","email":"%s","password":"%s"}
                """.formatted(username, email, password);
    }

    private String loginJson(String username, String password) {
        return """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
    }

    private String employeeJson(String name, String email, String department, int salary, String designation) {
        return """
                {"name":"%s","email":"%s","department":"%s","salary":%d,"designation":"%s"}
                """.formatted(name, email, department, salary, designation);
    }

    private Employee employee(String name, String email, String department, String salary, String designation) {
        return new Employee(name, email, department, new BigDecimal(salary), designation);
    }
}
