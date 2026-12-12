package com.example.catalog.checkout.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "checkout_events")
public class CheckoutEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int rating;

    private long points;

    private int priority;

    private String reference;

    protected CheckoutEvent() {
    }

    public CheckoutEvent(String title, int rating, long points, int priority, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.rating = rating;
        this.points = points;
        this.priority = priority;
        this.reference = reference;
    }

    static CheckoutEvent fromEvent(String payload) {
        return new CheckoutEvent(payload, 0, 0L, 3, "n/a");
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

    public int getRating() {
        return rating;
    }

    public long getPoints() {
        return points;
    }

    public int getPriority() {
        return priority;
    }

    public String getReference() {
        return reference;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
