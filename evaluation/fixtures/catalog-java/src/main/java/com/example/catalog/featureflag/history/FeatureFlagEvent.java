package com.example.catalog.featureflag.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "feature_flag_events")
public class FeatureFlagEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String channel;

    private String locale;

    protected FeatureFlagEvent() {
    }

    public FeatureFlagEvent(String title, String channel, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.channel = channel;
        this.locale = locale;
    }

    static FeatureFlagEvent fromEvent(String payload) {
        return new FeatureFlagEvent(payload, "web", "ko-KR");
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

    public String getChannel() {
        return channel;
    }

    public String getLocale() {
        return locale;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
