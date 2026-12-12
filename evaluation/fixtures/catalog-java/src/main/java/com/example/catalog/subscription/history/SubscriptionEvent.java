package com.example.catalog.subscription.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "subscription_events")
public class SubscriptionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String reason;

    private long weightGrams;

    protected SubscriptionEvent() {
    }

    public SubscriptionEvent(long points, String reason, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.reason = reason;
        this.weightGrams = weightGrams;
    }

    static SubscriptionEvent fromEvent(String payload) {
        return new SubscriptionEvent(0L, "unspecified", 0L);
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

    public long getPoints() {
        return points;
    }

    public String getReason() {
        return reason;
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
