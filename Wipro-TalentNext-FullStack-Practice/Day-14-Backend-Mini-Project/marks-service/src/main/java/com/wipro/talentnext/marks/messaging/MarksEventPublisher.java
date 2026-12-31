package com.wipro.talentnext.marks.messaging;

import com.wipro.talentnext.marks.domain.Mark;
import com.wipro.talentnext.shared.events.MarksRecordedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
public class MarksEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(MarksEventPublisher.class);
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;
    public MarksEventPublisher(KafkaTemplate<Object, Object> kafkaTemplate,
                               @Value("${app.kafka.topics.marks-recorded:marks-recorded}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }
    public void publish(Mark mark) {
        var event = new MarksRecordedEvent(UUID.randomUUID().toString(), mark.getId(), mark.getStudentId(),
                mark.getCourseId(), mark.getSubject(), mark.getMarksObtained(), mark.getMaximumMarks(),
                mark.getGrade(), Instant.now());
        kafkaTemplate.send(topic, mark.getId().toString(), event).whenComplete((result, error) -> {
            if (error != null) log.error("Failed to publish MarksRecordedEvent for mark {}", mark.getId(), error);
            else log.info("Published MarksRecordedEvent for mark {}", mark.getId());
        });
    }
}
