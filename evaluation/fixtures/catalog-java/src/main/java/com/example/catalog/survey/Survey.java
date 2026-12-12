package com.example.catalog.survey;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "surveys")
public class Survey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String channel;

    private String reason;

    protected Survey() {
    }

    public Survey(long points, String channel, String reason) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.channel = channel;
        this.reason = reason;
    }

    static Survey fromEvent(String payload) {
        return new Survey(0L, "web", "unspecified");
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

    public String getChannel() {
        return channel;
    }

    public String getReason() {
        return reason;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
