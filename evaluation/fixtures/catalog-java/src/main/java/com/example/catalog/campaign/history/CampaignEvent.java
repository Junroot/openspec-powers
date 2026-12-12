package com.example.catalog.campaign.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "campaign_events")
public class CampaignEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private String locale;

    private int attempts;

    private long weightGrams;

    protected CampaignEvent() {
    }

    public CampaignEvent(String label, String locale, int attempts, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.locale = locale;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
    }

    static CampaignEvent fromEvent(String payload) {
        return new CampaignEvent(payload, "ko-KR", 0, 0L);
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

    public String getLocale() {
        return locale;
    }

    public int getAttempts() {
        return attempts;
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
