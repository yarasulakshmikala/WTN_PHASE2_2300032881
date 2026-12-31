package com.wipro.talentnext.students.service;

import com.wipro.talentnext.students.api.StudentRequest;
import com.wipro.talentnext.students.domain.Student;
import com.wipro.talentnext.students.exception.DuplicateStudentEmailException;
import com.wipro.talentnext.students.exception.StudentNotFoundException;
import com.wipro.talentnext.students.messaging.StudentEventPublisher;
import com.wipro.talentnext.students.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @Mock StudentEventPublisher publisher;
    @InjectMocks StudentService service;

    private StudentRequest request(String email) {
        return new StudentRequest("Asha Rao", email, "Computing", "555-0101", LocalDate.of(2002, 1, 1));
    }

    @Test
    void createStoresStudentAndPublishesRegistration() {
        when(repository.save(any(Student.class))).thenAnswer(call -> call.getArgument(0));
        var created = service.create(request("asha@example.test"));
        assertThat(created.name()).isEqualTo("Asha Rao");
        verify(publisher).publish(any(Student.class));
    }

    @Test
    void duplicateEmailIsRejectedBeforeSave() {
        when(repository.existsByEmailIgnoreCase("asha@example.test")).thenReturn(true);
        assertThatThrownBy(() -> service.create(request("asha@example.test")))
                .isInstanceOf(DuplicateStudentEmailException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void searchTrimsAndMapsResults() {
        when(repository.search("Asha", null, "Computing"))
                .thenReturn(List.of(new Student("Asha Rao", "asha@example.test", "Computing", null, null)));
        assertThat(service.search(" Asha ", null, "Computing")).hasSize(1);
    }

    @Test
    void getMissingStudentReturnsNotFound() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(404L)).isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void updateRejectsEmailUsedByAnotherStudent() {
        when(repository.findById(9L)).thenReturn(Optional.of(new Student("Old", "old@example.test", "IT", null, null)));
        when(repository.existsByEmailIgnoreCaseAndIdNot("asha@example.test", 9L)).thenReturn(true);
        assertThatThrownBy(() -> service.update(9L, request("asha@example.test")))
                .isInstanceOf(DuplicateStudentEmailException.class);
    }

    @Test
    void deleteRemovesExistingStudent() {
        Student existing = new Student("Asha", "a@example.test", "IT", null, null);
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        service.delete(3L);
        verify(repository).delete(existing);
    }
}
