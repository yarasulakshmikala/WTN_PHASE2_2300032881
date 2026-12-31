package com.wipro.talentnext.courses.api;

import com.wipro.talentnext.courses.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {
    @Autowired MockMvc mvc;
    @MockBean CourseService service;

    @Test
    void createCourseReturnsCreated() throws Exception {
        when(service.create(any())).thenReturn(new CourseResponse(3L, "Java", "CS101", null, 3));
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseName\":\"Java\",\"courseCode\":\"CS101\",\"credits\":3}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.courseCode").value("CS101"));
    }

    @Test
    void invalidCreditsAreRejected() throws Exception {
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseName\":\"Java\",\"courseCode\":\"CS101\",\"credits\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
