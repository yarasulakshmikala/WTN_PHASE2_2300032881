package com.wipro.talentnext.shared.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;

class EventSerializationTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void studentRegisteredEventRoundTripsAsJson() throws Exception {
        var event = new StudentRegisteredEvent("evt-1", 42L, "Asha", "asha@example.test", "Computing",
                Instant.parse("2026-01-01T10:00:00Z"));
        String json = mapper.writeValueAsString(event);
        var restored = mapper.readValue(json, StudentRegisteredEvent.class);
        assertThat(restored).isEqualTo(event);
    }

    @Test
    void marksEventUsesJsonFieldNames() throws Exception {
        var event = new MarksRecordedEvent("evt-2", 7L, 42L, 5L, "Java",
                java.math.BigDecimal.valueOf(92), java.math.BigDecimal.valueOf(100), "A", Instant.EPOCH);
        assertThat(mapper.writeValueAsString(event)).contains("\"studentId\":42", "\"grade\":\"A\"");
    }
}
