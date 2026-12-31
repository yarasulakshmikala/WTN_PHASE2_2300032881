package com.example.studentrestadvanced.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studentrestadvanced.dto.PageResponse;
import com.example.studentrestadvanced.dto.StudentDTO;
import com.example.studentrestadvanced.exception.GlobalExceptionHandler;
import com.example.studentrestadvanced.service.StudentService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class StudentControllerTest {

    private StudentService studentService;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        studentService = org.mockito.Mockito.mock(StudentService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new StudentController(studentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void createsStudentWithCreatedStatusAndLocation() throws Exception {
        when(studentService.createStudent(any(StudentDTO.class))).thenReturn(
                studentDTO(12L, "Lakshmi", "CSE", "lakshmi@example.com", "89.50"));

        mockMvc.perform(post("/students")
                        .contentType("application/json")
                        .content("""
                                {
                                  "studentName": "Lakshmi",
                                  "department": "CSE",
                                  "email": "lakshmi@example.com",
                                  "marks": 89.50
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/students/12"))
                .andExpect(jsonPath("$.studentId").value(12));
    }

    @Test
    void rejectsInvalidStudentInputWithFieldErrors() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType("application/json")
                        .content("""
                                {
                                  "studentName": " ",
                                  "department": "",
                                  "email": "not-an-email",
                                  "marks": 101
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.studentName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());
        verifyNoInteractions(studentService);
    }

    @Test
    void returnsPaginatedStudentsAndRejectsInvalidPagingAndSorting() throws Exception {
        var pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "marks"));
        when(studentService.getStudents(pageable, "marks", "desc")).thenReturn(
                new PageResponse<>(List.of(studentDTO(1L, "Asha", "CSE", "asha@example.com", "95")),
                        0, 5, 1, 1, true, true, "marks", "desc"));

        mockMvc.perform(get("/students?page=0&size=5&sortBy=marks&direction=desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].studentName").value("Asha"));

        mockMvc.perform(get("/students?page=-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Page number cannot be negative"));
        mockMvc.perform(get("/students?size=101"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/students?sortBy=email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "sortBy must be one of: studentName, marks, studentId"));
        mockMvc.perform(get("/students?direction=sideways"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/students/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "A request parameter or JSON value is invalid"));
        verify(studentService).getStudents(pageable, "marks", "desc");
    }

    @Test
    void delegatesSearchDepartmentAndMarksFilters() throws Exception {
        when(studentService.searchByName("Lakshmi")).thenReturn(List.of());
        when(studentService.findByDepartment("CSE")).thenReturn(List.of());
        when(studentService.findByMarksRange(new BigDecimal("60"), new BigDecimal("90"))).thenReturn(List.of());
        when(studentService.findWithMarksAtLeast(new BigDecimal("75"))).thenReturn(List.of());

        mockMvc.perform(get("/students/search?name=Lakshmi")).andExpect(status().isOk());
        mockMvc.perform(get("/students/department/CSE")).andExpect(status().isOk());
        mockMvc.perform(get("/students/marks?min=60&max=90")).andExpect(status().isOk());
        mockMvc.perform(get("/students/marks/above?value=75")).andExpect(status().isOk());
        mockMvc.perform(get("/students/marks?min=91&max=60"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("min cannot be greater than max"));

        verify(studentService).searchByName("Lakshmi");
        verify(studentService).findByDepartment("CSE");
        verify(studentService).findByMarksRange(new BigDecimal("60"), new BigDecimal("90"));
        verify(studentService).findWithMarksAtLeast(new BigDecimal("75"));
    }

    private StudentDTO studentDTO(Long id, String name, String department, String email, String marks) {
        return new StudentDTO(id, name, department, email, new BigDecimal(marks));
    }
}
