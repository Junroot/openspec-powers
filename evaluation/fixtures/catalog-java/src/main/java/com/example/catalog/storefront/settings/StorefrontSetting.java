package com.example.catalog.storefront.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "storefront_settings")
public class StorefrontSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long points;

    private String channel;

    private boolean active;

    private String locale;

    protected StorefrontSetting() {
    }

    public StorefrontSetting(String title, long points, String channel, boolean active, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.points = points;
        this.channel = channel;
        this.active = active;
        this.locale = locale;
    }

    static StorefrontSetting fromEvent(String payload) {
        return new StorefrontSetting(payload, 0L, "web", true, "ko-KR");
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

    public long getPoints() {
        return points;
    }

    public String getChannel() {
        return channel;
    }

    public boolean isActive() {
        return active;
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
