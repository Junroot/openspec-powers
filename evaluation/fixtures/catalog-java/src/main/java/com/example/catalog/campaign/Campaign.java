package com.example.catalog.campaign;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String reason;

    private boolean active;

    private String locale;

    private long weightGrams;

    protected Campaign() {
    }

    public Campaign(String note, String reason, boolean active, String locale, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.reason = reason;
        this.active = active;
        this.locale = locale;
        this.weightGrams = weightGrams;
    }

    static Campaign fromEvent(String payload) {
        return new Campaign(payload, "unspecified", true, "ko-KR", 0L);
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

    public String getReason() {
        return reason;
    }

    public boolean isActive() {
        return active;
    }

    public String getLocale() {
        return locale;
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
