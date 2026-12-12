package com.example.catalog.membership.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "membership_events")
public class MembershipEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long points;

    private int quantity;

    private String channel;

    private String reason;

    protected MembershipEvent() {
    }

    public MembershipEvent(String title, long points, int quantity, String channel, String reason) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.points = points;
        this.quantity = quantity;
        this.channel = channel;
        this.reason = reason;
    }

    static MembershipEvent fromEvent(String payload) {
        return new MembershipEvent(payload, 0L, 1, "web", "unspecified");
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

    public int getQuantity() {
        return quantity;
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
