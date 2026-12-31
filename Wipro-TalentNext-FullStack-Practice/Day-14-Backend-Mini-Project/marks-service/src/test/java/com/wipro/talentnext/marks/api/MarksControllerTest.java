package com.wipro.talentnext.marks.api;

import com.wipro.talentnext.marks.service.MarksService;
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

@WebMvcTest(MarksController.class)
class MarksControllerTest {
    @Autowired MockMvc mvc;
    @MockBean MarksService service;

    @Test
    void invalidMarkRequestIsRejectedByValidation() throws Exception {
        mvc.perform(post("/api/marks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":0,\"courseId\":2,\"subject\":\"\",\"marksObtained\":10,\"maximumMarks\":100}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void summaryRouteReturnsCalculatedResult() throws Exception {
        when(service.summary(4L)).thenReturn(new MarksSummary(4L, java.math.BigDecimal.TEN,
                java.math.BigDecimal.valueOf(20), java.math.BigDecimal.valueOf(50), "F", java.util.List.of()));
        mvc.perform(get("/api/marks/student/4/summary"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.percentage").value(50));
    }
}
