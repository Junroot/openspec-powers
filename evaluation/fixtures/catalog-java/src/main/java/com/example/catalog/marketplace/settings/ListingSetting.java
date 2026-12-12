package com.example.catalog.marketplace.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "listing_settings")
public class ListingSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String channel;

    private String region;

    private int attempts;

    private Long itemId;

    protected ListingSetting() {
    }

    public ListingSetting(String note, String channel, String region, int attempts, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.channel = channel;
        this.region = region;
        this.attempts = attempts;
        this.itemId = itemId;
    }

    static ListingSetting fromEvent(String payload) {
        return new ListingSetting(payload, "web", "KR", 0, null);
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

    public String getChannel() {
        return channel;
    }

    public String getRegion() {
        return region;
    }

    public int getAttempts() {
        return attempts;
    }

    public Long getItemId() {
        return itemId;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
