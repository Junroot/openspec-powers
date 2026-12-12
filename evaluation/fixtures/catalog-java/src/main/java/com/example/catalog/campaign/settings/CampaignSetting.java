package com.example.catalog.campaign.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "campaign_settings")
public class CampaignSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private boolean active;

    private long weightGrams;

    protected CampaignSetting() {
    }

    public CampaignSetting(String title, boolean active, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.active = active;
        this.weightGrams = weightGrams;
    }

    static CampaignSetting fromEvent(String payload) {
        return new CampaignSetting(payload, true, 0L);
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

    public String getTitle() {
        return title;
    }

    public boolean isActive() {
        return active;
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
