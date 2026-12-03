package com.example.microrecipient;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class QueuePollingScheduler {
    private static final Logger log = LoggerFactory.getLogger(QueuePollingScheduler.class);

    private final RabbitTemplate rabbitTemplate;
    private final NotificationBuffer buffer;
    private final MeterRegistry meterRegistry;

    public QueuePollingScheduler(
            RabbitTemplate rabbitTemplate,
            NotificationBuffer buffer,
            MeterRegistry meterRegistry) {
        this.rabbitTemplate = rabbitTemplate;
        this.buffer = buffer;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedDelayString = "${app.recipient.poll-interval-ms:5000}")
    public void pollQueue() {
        String message = (String) rabbitTemplate.receiveAndConvert("notifications");
        if (message != null) {
            buffer.add(message);
            meterRegistry.counter("notifications.received").increment();
            log.info("Collected one message from RabbitMQ");
        } else {
            log.debug("No messages available in RabbitMQ");
        }
    }
}
