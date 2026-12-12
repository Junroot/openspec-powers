package com.example.catalog.giftwrap.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_wrap_events")
public class GiftWrapEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int priority;

    private Long customerId;

    private int attempts;

    private long weightGrams;

    private Long itemId;

    protected GiftWrapEvent() {
    }

    public GiftWrapEvent(String note, int priority, Long customerId, int attempts, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.priority = priority;
        this.customerId = customerId;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static GiftWrapEvent fromEvent(String payload) {
        return new GiftWrapEvent(payload, 3, null, 0, 0L, null);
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

    public int getPriority() {
        return priority;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public int getAttempts() {
        return attempts;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public Long getItemId() {
        return itemId;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
