package com.wipro.talentnext.shared.events;

import java.time.Instant;

public record CourseCreatedEvent(String eventId, Long courseId, String courseName, String courseCode,
                                 Instant occurredAt) {
}
