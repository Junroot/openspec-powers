package com.example.catalog.review.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "review_events")
public class ReviewEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String channel;

    private long amountCents;

    private Long customerId;

    private long weightGrams;

    protected ReviewEvent() {
    }

    public ReviewEvent(int rating, String channel, long amountCents, Long customerId, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.channel = channel;
        this.amountCents = amountCents;
        this.customerId = customerId;
        this.weightGrams = weightGrams;
    }

    static ReviewEvent fromEvent(String payload) {
        return new ReviewEvent(0, "web", 0L, null, 0L);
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

    public String getChannel() {
        return channel;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public Long getCustomerId() {
        return customerId;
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
