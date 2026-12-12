package com.example.catalog.referral.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "referral_events")
public class ReferralEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private String reason;

    private boolean active;

    private long weightGrams;

    private Long itemId;

    protected ReferralEvent() {
    }

    public ReferralEvent(String label, String reason, boolean active, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.reason = reason;
        this.active = active;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static ReferralEvent fromEvent(String payload) {
        return new ReferralEvent(payload, "unspecified", true, 0L, null);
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

    public String getLabel() {
        return label;
    }

    public String getReason() {
        return reason;
    }

    public boolean isActive() {
        return active;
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
