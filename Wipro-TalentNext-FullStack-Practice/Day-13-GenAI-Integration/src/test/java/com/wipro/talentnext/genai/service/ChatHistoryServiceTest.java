package com.wipro.talentnext.genai.service;

import com.wipro.talentnext.genai.dto.ChatResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatHistoryServiceTest {

    @Test
    void returnsNewestFirstAndCapsHistoryAtFiveHundred() {
        ChatHistoryService history = new ChatHistoryService();
        for (int index = 0; index < 501; index++) {
            history.add(new ChatResponse("conversation-" + index, "prompt-" + index, "response",
                    "test-model", Instant.ofEpochSecond(index)));
        }

        assertEquals(500, history.getRecent().size());
        assertEquals("conversation-500", history.getRecent().get(0).conversationId());
        assertEquals("conversation-1", history.getRecent().get(499).conversationId());
        assertThrows(UnsupportedOperationException.class, () -> history.getRecent().clear());
    }
}
