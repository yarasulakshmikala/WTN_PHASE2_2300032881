package com.wipro.talentnext.students.messaging;

import com.wipro.talentnext.students.domain.Student;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import java.util.concurrent.CompletableFuture;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StudentEventPublisherTest {
    @SuppressWarnings("unchecked")
    @Test
    void sendsRegistrationEventToConfiguredTopic() {
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        when(template.send(anyString(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        var publisher = new StudentEventPublisher(template, "student-registered");
        Student student = mock(Student.class);
        when(student.getId()).thenReturn(15L);
        when(student.getName()).thenReturn("Asha");
        when(student.getEmail()).thenReturn("asha@example.test");
        when(student.getDepartment()).thenReturn("Computing");
        publisher.publish(student);
        verify(template).send(eq("student-registered"), any(), any());
    }
}
