package com.example.microcollector;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Gauge;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CollectionScheduler {
    private static final Logger log = LoggerFactory.getLogger(CollectionScheduler.class);

    private final RecipientClient recipientClient;
    private final SavedMessageRepository repository;
    private final MeterRegistry meterRegistry;
    private final AtomicInteger randomGaugeValue = new AtomicInteger();

    public CollectionScheduler(
            RecipientClient recipientClient,
            SavedMessageRepository repository,
            MeterRegistry meterRegistry) {
        this.recipientClient = recipientClient;
        this.repository = repository;
        this.meterRegistry = meterRegistry;
        Gauge.builder("collector.random.value", randomGaugeValue, AtomicInteger::get)
                .description("A sample randomized collector metric")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelayString = "${app.collector.poll-interval-ms:25000}")
    public void collectOneMessage() {
        randomGaugeValue.set(ThreadLocalRandom.current().nextInt(0, 101));
        ResponseEntity<RecipientClient.RecipientMessage> response = recipientClient.receiveOne();
        RecipientClient.RecipientMessage body = response.getBody();
        if (response.getStatusCode().is2xxSuccessful() && body != null) {
            repository.save(new SavedMessage(body.message(), Instant.now()));
            meterRegistry.counter("collector.messages.saved").increment();
            log.info("Collected and persisted one message");
        } else {
            log.info("No message available from micro-recipient");
        }
    }
}
