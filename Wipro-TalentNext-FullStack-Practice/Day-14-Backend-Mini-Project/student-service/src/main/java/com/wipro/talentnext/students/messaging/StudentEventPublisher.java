package com.wipro.talentnext.students.messaging;

import com.wipro.talentnext.shared.events.StudentRegisteredEvent;
import com.wipro.talentnext.students.domain.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
public class StudentEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(StudentEventPublisher.class);
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;

    public StudentEventPublisher(KafkaTemplate<Object, Object> kafkaTemplate,
                                 @Value("${app.kafka.topics.student-registered:student-registered}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(Student student) {
        var event = new StudentRegisteredEvent(UUID.randomUUID().toString(), student.getId(), student.getName(),
                student.getEmail(), student.getDepartment(), Instant.now());
        kafkaTemplate.send(topic, student.getId().toString(), event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to publish StudentRegisteredEvent for student {}", student.getId(), error);
                    } else {
                        log.info("Published StudentRegisteredEvent for student {}", student.getId());
                    }
                });
    }
}
