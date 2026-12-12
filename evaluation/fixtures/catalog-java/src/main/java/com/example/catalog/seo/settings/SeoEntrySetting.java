package com.example.catalog.seo.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "seo_entry_settings")
public class SeoEntrySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String region;

    private long amountCents;

    private boolean active;

    protected SeoEntrySetting() {
    }

    public SeoEntrySetting(String region, long amountCents, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.region = region;
        this.amountCents = amountCents;
        this.active = active;
    }

    static SeoEntrySetting fromEvent(String payload) {
        return new SeoEntrySetting("KR", 0L, true);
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

    public String getRegion() {
        return region;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
