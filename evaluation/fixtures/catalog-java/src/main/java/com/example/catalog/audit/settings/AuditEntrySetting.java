package com.example.catalog.audit.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "audit_entry_settings")
public class AuditEntrySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String region;

    private String reason;

    private long weightGrams;

    protected AuditEntrySetting() {
    }

    public AuditEntrySetting(int rating, String region, String reason, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.region = region;
        this.reason = reason;
        this.weightGrams = weightGrams;
    }

    static AuditEntrySetting fromEvent(String payload) {
        return new AuditEntrySetting(0, "KR", "unspecified", 0L);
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

    public String getRegion() {
        return region;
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
