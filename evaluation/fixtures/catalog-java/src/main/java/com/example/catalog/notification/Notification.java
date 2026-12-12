package com.example.catalog.notification;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private long amountCents;

    private String locale;

    private int attempts;

    private long weightGrams;

    private Long itemId;

    protected Notification() {
    }

    public Notification(String channel, long amountCents, String locale, int attempts, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.amountCents = amountCents;
        this.locale = locale;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static Notification fromEvent(String payload) {
        return new Notification("web", 0L, "ko-KR", 0, 0L, null);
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

    public String getChannel() {
        return channel;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public String getLocale() {
        return locale;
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
