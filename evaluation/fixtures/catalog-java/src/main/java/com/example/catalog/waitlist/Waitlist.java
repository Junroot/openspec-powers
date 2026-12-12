package com.example.catalog.waitlist;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "waitlists")
public class Waitlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private long amountCents;

    private Long customerId;

    private boolean active;

    private long weightGrams;

    protected Waitlist() {
    }

    public Waitlist(long points, long amountCents, Long customerId, boolean active, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.amountCents = amountCents;
        this.customerId = customerId;
        this.active = active;
        this.weightGrams = weightGrams;
    }

    static Waitlist fromEvent(String payload) {
        return new Waitlist(0L, 0L, null, true, 0L);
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

    public long getAmountCents() {
        return amountCents;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public boolean isActive() {
        return active;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
