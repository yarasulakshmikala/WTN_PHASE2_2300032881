package com.wipro.talentnext.courses.messaging;

import com.wipro.talentnext.courses.domain.Course;
import com.wipro.talentnext.courses.domain.Enrollment;
import com.wipro.talentnext.shared.events.CourseCreatedEvent;
import com.wipro.talentnext.shared.events.StudentEnrolledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
public class CourseEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(CourseEventPublisher.class);
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String courseTopic;
    private final String enrollmentTopic;

    public CourseEventPublisher(KafkaTemplate<Object, Object> kafkaTemplate,
                                @Value("${app.kafka.topics.course-created:course-created}") String courseTopic,
                                @Value("${app.kafka.topics.student-enrolled:student-enrolled}") String enrollmentTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.courseTopic = courseTopic;
        this.enrollmentTopic = enrollmentTopic;
    }

    public void publish(Course course) {
        send(courseTopic, course.getId().toString(), new CourseCreatedEvent(UUID.randomUUID().toString(),
                course.getId(), course.getCourseName(), course.getCourseCode(), Instant.now()), "course", course.getId());
    }

    public void publish(Enrollment enrollment) {
        send(enrollmentTopic, enrollment.getId().toString(), new StudentEnrolledEvent(UUID.randomUUID().toString(),
                enrollment.getId(), enrollment.getCourse().getId(), enrollment.getStudentId(), Instant.now()),
                "enrollment", enrollment.getId());
    }

    private void send(String topic, String key, Object event, String kind, Long id) {
        kafkaTemplate.send(topic, key, event).whenComplete((result, error) -> {
            if (error != null) {
                log.error("Failed to publish {} event {}", kind, id, error);
            } else {
                log.info("Published {} event {}", kind, id);
            }
        });
    }
}
