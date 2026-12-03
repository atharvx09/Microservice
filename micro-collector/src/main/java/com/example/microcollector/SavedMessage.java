package com.example.microcollector;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "saved_messages")
public class SavedMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private Instant collectedAt;

    protected SavedMessage() { }

    public SavedMessage(String message, Instant collectedAt) {
        this.message = message;
        this.collectedAt = collectedAt;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCollectedAt() {
        return collectedAt;
    }
}
