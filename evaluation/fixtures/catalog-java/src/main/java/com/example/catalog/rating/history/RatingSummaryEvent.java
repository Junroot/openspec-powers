package com.example.catalog.rating.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "rating_summary_events")
public class RatingSummaryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int rating;

    private int quantity;

    private Long customerId;

    private boolean active;

    protected RatingSummaryEvent() {
    }

    public RatingSummaryEvent(String note, int rating, int quantity, Long customerId, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.rating = rating;
        this.quantity = quantity;
        this.customerId = customerId;
        this.active = active;
    }

    static RatingSummaryEvent fromEvent(String payload) {
        return new RatingSummaryEvent(payload, 0, 1, null, true);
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

    public int getRating() {
        return rating;
    }

    public int getQuantity() {
        return quantity;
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
