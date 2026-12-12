package com.example.catalog.wishlist.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "wishlist_events")
public class WishlistEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String channel;

    private String reason;

    protected WishlistEvent() {
    }

    public WishlistEvent(String title, String channel, String reason) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.channel = channel;
        this.reason = reason;
    }

    static WishlistEvent fromEvent(String payload) {
        return new WishlistEvent(payload, "web", "unspecified");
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
