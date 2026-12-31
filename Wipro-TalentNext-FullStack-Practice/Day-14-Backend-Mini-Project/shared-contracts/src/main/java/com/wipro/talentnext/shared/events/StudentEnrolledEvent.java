package com.wipro.talentnext.shared.events;

import java.time.Instant;

public record StudentEnrolledEvent(String eventId, Long enrollmentId, Long courseId, Long studentId,
                                   Instant occurredAt) {
}
