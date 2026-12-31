package com.agriconnect;

import com.agriconnect.dto.auth.LoginRequest;
import com.agriconnect.dto.auth.RegisterRequest;
import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.Role;
import com.agriconnect.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        // Ensure clean state via @Transactional rollback
    }

    @Test
    void buyerCanRegisterLoginAndAccessMe() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test Buyer");
        req.setEmail("testbuyer@example.com");
        req.setPhone("9811111111");
        req.setPassword("Secure@123");
        req.setRole(Role.BUYER);

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.role").value("BUYER"))
                .andReturn();

        JsonNode root = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String token = root.path("data").path("token").asText();

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("testbuyer@example.com"));

        // Duplicate email must fail with 409
        req.setPhone("9811111112");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void adminSelfRegistrationIsForbidden() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Sneaky Admin");
        req.setEmail("adminhack@example.com");
        req.setPhone("9811111199");
        req.setPassword("Secure@123");
        req.setRole(Role.ADMIN);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void forgotAndResetPasswordFlowWorks() throws Exception {
        User user = new User();
        user.setFullName("Reset User");
        user.setEmail("reset@example.com");
        user.setPhone("9822222222");
        user.setPasswordHash(passwordEncoder.encode("OldPass@123"));
        user.setRole(Role.BUYER);
        user.setActive(true);
        userRepository.save(user);

        MvcResult forgotRes = mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reset@example.com\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String resetToken = objectMapper.readTree(forgotRes.getResponse().getContentAsString())
                .path("data").path("demoResetToken").asText();
        assertFalse(resetToken.isBlank());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + resetToken + "\",\"newPassword\":\"NewPass@123\"}"))
                .andExpect(status().isOk());

        LoginRequest login = new LoginRequest();
        login.setEmail("reset@example.com");
        login.setPassword("NewPass@123");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/cart")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
    }
}
