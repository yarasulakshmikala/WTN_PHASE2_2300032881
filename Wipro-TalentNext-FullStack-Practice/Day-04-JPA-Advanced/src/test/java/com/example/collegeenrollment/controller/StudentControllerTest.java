package com.example.collegeenrollment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.collegeenrollment.dto.DepartmentResponse;
import com.example.collegeenrollment.dto.StudentProfileResponse;
import com.example.collegeenrollment.dto.StudentRequest;
import com.example.collegeenrollment.dto.StudentResponse;
import com.example.collegeenrollment.exception.DuplicateResourceException;
import com.example.collegeenrollment.exception.GlobalExceptionHandler;
import com.example.collegeenrollment.exception.ResourceNotFoundException;
import com.example.collegeenrollment.service.StudentService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class StudentControllerTest {

    private StudentService studentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        studentService = mock(StudentService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new StudentController(studentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createReturns201AndNestedStudentDetails() throws Exception {
        when(studentService.create(any(StudentRequest.class))).thenReturn(new StudentResponse(
                7L,
                "Asha Rao",
                "asha@example.com",
                new DepartmentResponse(2L, "Computer Science", "CSE"),
                new StudentProfileResponse(9L, "555-0101", "12 Main Street", LocalDate.of(2002, 5, 10))));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Asha Rao",
                                  "email":"asha@example.com",
                                  "departmentId":2,
                                  "profile":{"phoneNumber":"555-0101","address":"12 Main Street","dateOfBirth":"2002-05-10"}
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/students/7"))
                .andExpect(jsonPath("$.department.code").value("CSE"))
                .andExpect(jsonPath("$.profile.phoneNumber").value("555-0101"));
    }

    @Test
    void invalidEmailReturns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"bad-email","departmentId":2}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void missingStudentReturns404() throws Exception {
        when(studentService.findById(404L)).thenThrow(new ResourceNotFoundException("Student 404 was not found"));

        mockMvc.perform(get("/api/students/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student 404 was not found"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        when(studentService.create(any(StudentRequest.class)))
                .thenThrow(new DuplicateResourceException("Student email is already in use"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"asha@example.com","departmentId":2}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Student email is already in use"));
    }
}
