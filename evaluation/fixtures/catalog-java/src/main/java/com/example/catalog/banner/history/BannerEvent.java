package com.example.catalog.banner.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "banner_events")
public class BannerEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private long points;

    private String channel;

    protected BannerEvent() {
    }

    public BannerEvent(String note, long points, String channel) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.points = points;
        this.channel = channel;
    }

    static BannerEvent fromEvent(String payload) {
        return new BannerEvent(payload, 0L, "web");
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

    public long getPoints() {
        return points;
    }

    public String getChannel() {
        return channel;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
