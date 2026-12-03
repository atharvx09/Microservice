package com.example.microcollector;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

@Component
public class RecipientClient {
    private final RestClient restClient;

    public RecipientClient(RestClient.Builder builder, @Value("${app.recipient.url:http://micro-recipient:8080}") String recipientUrl) {
        this.restClient = builder
                .baseUrl(recipientUrl)
                .build();
    }

    public ResponseEntity<RecipientMessage> receiveOne() {
        return restClient.get()
                .uri("/message")
                .retrieve()
                .toEntity(RecipientMessage.class);
    }

    public record RecipientMessage(String message) { }
}
