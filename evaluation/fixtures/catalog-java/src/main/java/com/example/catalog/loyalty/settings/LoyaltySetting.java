package com.example.catalog.loyalty.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "loyalty_settings")
public class LoyaltySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String reason;

    private String locale;

    private String reference;

    private long weightGrams;

    protected LoyaltySetting() {
    }

    public LoyaltySetting(long points, String reason, String locale, String reference, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.reason = reason;
        this.locale = locale;
        this.reference = reference;
        this.weightGrams = weightGrams;
    }

    static LoyaltySetting fromEvent(String payload) {
        return new LoyaltySetting(0L, "unspecified", "ko-KR", "n/a", 0L);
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

    public String getLocale() {
        return locale;
    }

    public String getReference() {
        return reference;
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
