package com.example.catalog.storefront.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "storefront_events")
public class StorefrontEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String region;

    private int attempts;

    protected StorefrontEvent() {
    }

    public StorefrontEvent(String channel, String region, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.region = region;
        this.attempts = attempts;
    }

    static StorefrontEvent fromEvent(String payload) {
        return new StorefrontEvent("web", "KR", 0);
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

    public String getRegion() {
        return region;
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
