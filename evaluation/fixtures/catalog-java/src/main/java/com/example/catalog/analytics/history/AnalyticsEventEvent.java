package com.example.catalog.analytics.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "analytics_event_events")
public class AnalyticsEventEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private int priority;

    private String region;

    private boolean active;

    protected AnalyticsEventEvent() {
    }

    public AnalyticsEventEvent(String channel, int priority, String region, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.priority = priority;
        this.region = region;
        this.active = active;
    }

    static AnalyticsEventEvent fromEvent(String payload) {
        return new AnalyticsEventEvent("web", 3, "KR", true);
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

    public int getPriority() {
        return priority;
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
