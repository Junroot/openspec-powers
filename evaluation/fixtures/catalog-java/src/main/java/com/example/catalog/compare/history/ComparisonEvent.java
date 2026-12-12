package com.example.catalog.compare.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "comparison_events")
public class ComparisonEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String reason;

    private long amountCents;

    private Long itemId;

    protected ComparisonEvent() {
    }

    public ComparisonEvent(String channel, String reason, long amountCents, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.reason = reason;
        this.amountCents = amountCents;
        this.itemId = itemId;
    }

    static ComparisonEvent fromEvent(String payload) {
        return new ComparisonEvent("web", "unspecified", 0L, null);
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

    public String getReason() {
        return reason;
    }

    public long getAmountCents() {
        return amountCents;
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
