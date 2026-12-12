package com.example.catalog.pickup.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "pickup_point_events")
public class PickupPointEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int priority;

    private boolean active;

    private int attempts;

    protected PickupPointEvent() {
    }

    public PickupPointEvent(int priority, boolean active, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.priority = priority;
        this.active = active;
        this.attempts = attempts;
    }

    static PickupPointEvent fromEvent(String payload) {
        return new PickupPointEvent(3, true, 0);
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

    public int getPriority() {
        return priority;
    }

    public boolean isActive() {
        return active;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
