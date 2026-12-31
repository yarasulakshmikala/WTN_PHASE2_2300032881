package com.wipro.talentnext.courses.messaging;

import com.wipro.talentnext.shared.events.StudentRegisteredEvent;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class StudentRegisteredEventHandlerTest {
    private final StudentRegisteredEventHandler handler = new StudentRegisteredEventHandler();

    @Test
    void malformedEventFailsForConfiguredRetryAndDltHandler() {
        assertThatThrownBy(() -> handler.handle(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validStudentEventIsAccepted() {
        handler.handle(new StudentRegisteredEvent("evt-1", 10L, "Asha", "a@example.test", "Computing", Instant.now()));
    }
}
