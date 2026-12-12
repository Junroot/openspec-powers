package com.example.catalog.subscription;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private int priority;

    private String reason;

    private String reference;

    protected Subscription() {
    }

    public Subscription(int rating, int priority, String reason, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.priority = priority;
        this.reason = reason;
        this.reference = reference;
    }

    static Subscription fromEvent(String payload) {
        return new Subscription(0, 3, "unspecified", "n/a");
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

    public int getRating() {
        return rating;
    }

    public int getPriority() {
        return priority;
    }

    public String getReason() {
        return reason;
    }

    public String getReference() {
        return reference;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
