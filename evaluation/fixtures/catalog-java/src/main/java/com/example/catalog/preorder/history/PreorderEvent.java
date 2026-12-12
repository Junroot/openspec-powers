package com.example.catalog.preorder.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "preorder_events")
public class PreorderEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private Long customerId;

    private int attempts;

    protected PreorderEvent() {
    }

    public PreorderEvent(String note, Long customerId, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.customerId = customerId;
        this.attempts = attempts;
    }

    static PreorderEvent fromEvent(String payload) {
        return new PreorderEvent(payload, null, 0);
    }

    public Long getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getNote() {
        return note;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
