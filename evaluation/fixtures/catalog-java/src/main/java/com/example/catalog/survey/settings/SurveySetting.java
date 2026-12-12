package com.example.catalog.survey.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "survey_settings")
public class SurveySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String reason;

    private boolean active;

    private String reference;

    private int attempts;

    protected SurveySetting() {
    }

    public SurveySetting(String reason, boolean active, String reference, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.reason = reason;
        this.active = active;
        this.reference = reference;
        this.attempts = attempts;
    }

    static SurveySetting fromEvent(String payload) {
        return new SurveySetting("unspecified", true, "n/a", 0);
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

    public String getReason() {
        return reason;
    }

    public boolean isActive() {
        return active;
    }

    public String getReference() {
        return reference;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
