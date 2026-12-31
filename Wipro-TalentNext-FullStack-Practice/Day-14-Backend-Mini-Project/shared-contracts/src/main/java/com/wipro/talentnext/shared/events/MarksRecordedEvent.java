package com.wipro.talentnext.shared.events;

import java.math.BigDecimal;
import java.time.Instant;

public record MarksRecordedEvent(String eventId, Long markId, Long studentId, Long courseId,
                                 String subject, BigDecimal marksObtained, BigDecimal maximumMarks,
                                 String grade, Instant occurredAt) {
}
