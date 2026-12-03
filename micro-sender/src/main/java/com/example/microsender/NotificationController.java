package com.example.microsender;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class NotificationController {
    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final RabbitTemplate rabbitTemplate;
    private final MeterRegistry meterRegistry;

    public NotificationController(RabbitTemplate rabbitTemplate, MeterRegistry meterRegistry) {
        this.rabbitTemplate = rabbitTemplate;
        this.meterRegistry = meterRegistry;
    }

    @PostMapping("/notification")
    public NotificationResponse send(@RequestBody NotificationRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message must not be blank");
        }
        log.info("Notification received for user={}", request.user());
        rabbitTemplate.convertAndSend("notifications", request.message());
        meterRegistry.counter("notifications.sent").increment();
        return new NotificationResponse("queued");
    }

    public record NotificationRequest(String user, String message) { }
    public record NotificationResponse(String status) { }
}
