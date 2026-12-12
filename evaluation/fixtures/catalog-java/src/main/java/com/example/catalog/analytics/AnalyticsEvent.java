package com.example.catalog.analytics;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "analytics_events")
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private String reason;

    private String reference;

    private int attempts;

    private long weightGrams;

    protected AnalyticsEvent() {
    }

    public AnalyticsEvent(int quantity, String reason, String reference, int attempts, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.reason = reason;
        this.reference = reference;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
    }

    static AnalyticsEvent fromEvent(String payload) {
        return new AnalyticsEvent(1, "unspecified", "n/a", 0, 0L);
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

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getReference() {
        return reference;
    }

    public int getAttempts() {
        return attempts;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
