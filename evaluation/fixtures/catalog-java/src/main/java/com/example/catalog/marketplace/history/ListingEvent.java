package com.example.catalog.marketplace.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "listing_events")
public class ListingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int quantity;

    private int priority;

    private String region;

    private String reason;

    private Long itemId;

    protected ListingEvent() {
    }

    public ListingEvent(long points, int quantity, int priority, String region, String reason, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.quantity = quantity;
        this.priority = priority;
        this.region = region;
        this.reason = reason;
        this.itemId = itemId;
    }

    static ListingEvent fromEvent(String payload) {
        return new ListingEvent(0L, 1, 3, "KR", "unspecified", null);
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

    public int getQuantity() {
        return quantity;
    }

    public int getPriority() {
        return priority;
    }

    public String getRegion() {
        return region;
    }

    public String getReason() {
        return reason;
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
