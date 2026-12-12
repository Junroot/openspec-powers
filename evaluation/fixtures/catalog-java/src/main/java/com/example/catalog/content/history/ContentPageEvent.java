package com.example.catalog.content.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "content_page_events")
public class ContentPageEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String channel;

    private String region;

    private Long customerId;

    private boolean active;

    protected ContentPageEvent() {
    }

    public ContentPageEvent(int rating, String channel, String region, Long customerId, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.channel = channel;
        this.region = region;
        this.customerId = customerId;
        this.active = active;
    }

    static ContentPageEvent fromEvent(String payload) {
        return new ContentPageEvent(0, "web", "KR", null, true);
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

    public int getRating() {
        return rating;
    }

    public String getChannel() {
        return channel;
    }

    public String getRegion() {
        return region;
    }

    public Long getCustomerId() {
        return customerId;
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
