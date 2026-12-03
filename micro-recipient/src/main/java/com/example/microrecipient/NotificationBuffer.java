package com.example.microrecipient;

import java.util.concurrent.ConcurrentLinkedDeque;
import org.springframework.stereotype.Component;

@Component
public class NotificationBuffer {
    private final ConcurrentLinkedDeque<String> messages = new ConcurrentLinkedDeque<>();

    public void add(String message) {
        messages.addLast(message);
    }

    public String takeOne() {
        return messages.pollFirst();
    }
}
