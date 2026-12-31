package com.wipro.talentnext.courses.messaging;

import com.wipro.talentnext.shared.events.StudentRegisteredEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StudentRegisteredEventListener {
    private final StudentRegisteredEventHandler handler;

    public StudentRegisteredEventListener(StudentRegisteredEventHandler handler) {
        this.handler = handler;
    }

    @KafkaListener(topics = "${app.kafka.topics.student-registered:student-registered}",
            groupId = "${spring.kafka.consumer.group-id:course-service}")
    public void onStudentRegistered(StudentRegisteredEvent event) {
        handler.handle(event);
    }
}
