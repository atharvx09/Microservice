package com.example.microvisualizer;

import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SavedMessageController {
    private static final Logger log = LoggerFactory.getLogger(SavedMessageController.class);

    private final SavedMessageRepository repository;
    private final MeterRegistry meterRegistry;

    public SavedMessageController(SavedMessageRepository repository, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.meterRegistry = meterRegistry;
    }

    @GetMapping("/saved-messages")
    public List<SavedMessage> getSavedMessages() {
        meterRegistry.counter("visualizer.saved-messages.requests").increment();
        List<SavedMessage> messages = repository.findAll();
        log.info("Returned {} saved messages", messages.size());
        return messages;
    }
}
