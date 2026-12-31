package com.wipro.talentnext.shared.events;

import java.time.Instant;

public record StudentRegisteredEvent(String eventId, Long studentId, String name, String email,
                                     String department, Instant occurredAt) {
}
