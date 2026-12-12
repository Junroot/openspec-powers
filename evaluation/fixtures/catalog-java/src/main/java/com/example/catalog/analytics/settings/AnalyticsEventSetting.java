package com.example.catalog.analytics.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "analytics_event_settings")
public class AnalyticsEventSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String region;

    private boolean active;

    protected AnalyticsEventSetting() {
    }

    public AnalyticsEventSetting(long points, String region, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.region = region;
        this.active = active;
    }

    static AnalyticsEventSetting fromEvent(String payload) {
        return new AnalyticsEventSetting(0L, "KR", true);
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

    public String getRegion() {
        return region;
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
