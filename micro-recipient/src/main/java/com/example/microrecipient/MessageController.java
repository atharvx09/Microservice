package com.example.microrecipient;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {
    private static final Logger log = LoggerFactory.getLogger(MessageController.class);

    private final NotificationBuffer buffer;
    private final MeterRegistry meterRegistry;

    public MessageController(NotificationBuffer buffer, MeterRegistry meterRegistry) {
        this.buffer = buffer;
        this.meterRegistry = meterRegistry;
    }

    @GetMapping("/message")
    public ResponseEntity<MessageResponse> takeOne() {
        String message = buffer.takeOne();
        meterRegistry.counter("messages.requested").increment();
        log.info("GET /message returned {}", message == null ? "no message" : "one message");
        return message == null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(new MessageResponse(message));
    }

    public record MessageResponse(String message) { }
}
