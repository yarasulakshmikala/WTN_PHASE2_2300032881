package com.wipro.talentnext.genai.service;

import com.wipro.talentnext.genai.dto.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatHistoryService {

    private static final int MAX_ENTRIES = 500;

    private final ArrayDeque<ChatResponse> entries = new ArrayDeque<>();

    public synchronized void add(ChatResponse response) {
        entries.addFirst(response);
        while (entries.size() > MAX_ENTRIES) {
            entries.removeLast();
        }
    }

    public synchronized List<ChatResponse> getRecent() {
        return List.copyOf(new ArrayList<>(entries));
    }

    public synchronized void clear() {
        entries.clear();
    }
}
