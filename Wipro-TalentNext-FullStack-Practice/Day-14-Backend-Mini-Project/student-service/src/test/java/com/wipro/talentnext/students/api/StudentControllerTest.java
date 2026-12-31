package com.wipro.talentnext.students.api;

import com.wipro.talentnext.students.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired MockMvc mvc;
    @MockBean StudentService service;

    @Test
    void createReturnsCreatedStudent() throws Exception {
        when(service.create(any())).thenReturn(new StudentResponse(1L, "Asha", "asha@example.test",
                "Computing", null, null));
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"asha@example.test\",\"department\":\"Computing\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void invalidEmailReturnsStructuredValidationError() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"bad\",\"department\":\"Computing\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.validationErrors.email").exists());
        verifyNoInteractions(service);
    }

    @Test
    void listSupportsSearchCriteria() throws Exception {
        when(service.search("Asha", null, null)).thenReturn(List.of());
        mvc.perform(get("/api/students").param("name", "Asha")).andExpect(status().isOk());
    }
}
