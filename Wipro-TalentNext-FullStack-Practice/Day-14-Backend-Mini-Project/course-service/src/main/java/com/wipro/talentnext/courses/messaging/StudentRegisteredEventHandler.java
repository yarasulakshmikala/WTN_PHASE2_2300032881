package com.wipro.talentnext.courses.messaging;

import com.wipro.talentnext.shared.events.StudentRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class StudentRegisteredEventHandler {
    private static final Logger log = LoggerFactory.getLogger(StudentRegisteredEventHandler.class);

    public void handle(StudentRegisteredEvent event) {
        if (event == null || event.studentId() == null || event.eventId() == null) {
            throw new IllegalArgumentException("Student registration event is missing required identifiers");
        }
        log.info("Course Service received student registration event {} for student {}",
                event.eventId(), event.studentId());
    }
}
