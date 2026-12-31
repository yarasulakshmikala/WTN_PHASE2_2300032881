package com.wipro.talentnext.marks.service;

import com.wipro.talentnext.marks.api.MarksRequest;
import com.wipro.talentnext.marks.client.CourseServiceClient;
import com.wipro.talentnext.marks.client.CourseSummary;
import com.wipro.talentnext.marks.client.StudentServiceClient;
import com.wipro.talentnext.marks.client.StudentSummary;
import com.wipro.talentnext.marks.domain.Mark;
import com.wipro.talentnext.marks.exception.InvalidMarksException;
import com.wipro.talentnext.marks.exception.MarkNotFoundException;
import com.wipro.talentnext.marks.messaging.MarksEventPublisher;
import com.wipro.talentnext.marks.repository.MarkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
    @Mock MarkRepository repository;
    @Mock StudentServiceClient students;
    @Mock CourseServiceClient courses;
    @Mock MarksEventPublisher publisher;
    @InjectMocks MarksService service;

    private MarksRequest request(BigDecimal obtained, BigDecimal maximum) {
        return new MarksRequest(7L, 3L, "Java", obtained, maximum);
    }
    private void validReferences() {
        when(students.findStudent(7L)).thenReturn(new StudentSummary(7L, "Asha", "a@example.test", "IT", null, null));
        when(courses.findCourse(3L)).thenReturn(new CourseSummary(3L, "Java", "CS101", null, 3));
    }

    @Test
    void recordsMarksCalculatesGradeAndPublishes() {
        validReferences();
        when(repository.save(any(Mark.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.create(request(new BigDecimal("92"), new BigDecimal("100")));
        assertThat(result.grade()).isEqualTo("A");
        verify(publisher).publish(any(Mark.class));
    }

    @Test
    void rejectsObtainedMarksAboveMaximum() {
        validReferences();
        assertThatThrownBy(() -> service.create(request(new BigDecimal("101"), new BigDecimal("100"))))
                .isInstanceOf(InvalidMarksException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void listsMarksAfterValidatingStudent() {
        when(students.findStudent(7L)).thenReturn(new StudentSummary(7L, "Asha", "a@example.test", "IT", null, null));
        when(repository.findByStudentIdOrderByCourseIdAscSubjectAsc(7L)).thenReturn(List.of());
        assertThat(service.byStudent(7L)).isEmpty();
    }

    @Test
    void calculatesWeightedOverallPercentageAndGrade() {
        when(students.findStudent(7L)).thenReturn(new StudentSummary(7L, "Asha", "a@example.test", "IT", null, null));
        Mark first = mock(Mark.class);
        when(first.getMarksObtained()).thenReturn(new BigDecimal("80"));
        when(first.getMaximumMarks()).thenReturn(new BigDecimal("100"));
        Mark second = mock(Mark.class);
        when(second.getMarksObtained()).thenReturn(new BigDecimal("90"));
        when(second.getMaximumMarks()).thenReturn(new BigDecimal("100"));
        when(repository.findByStudentIdOrderByCourseIdAscSubjectAsc(7L)).thenReturn(List.of(first, second));
        var summary = service.summary(7L);
        assertThat(summary.totalMarks()).isEqualByComparingTo("170");
        assertThat(summary.percentage()).isEqualByComparingTo("85.00");
        assertThat(summary.grade()).isEqualTo("B");
    }

    @Test
    void deletingUnknownMarkReturnsNotFound() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(404L)).isInstanceOf(MarkNotFoundException.class);
    }
}
