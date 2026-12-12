package com.example.catalog.cart.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "cart_events")
public class CartEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private String channel;

    private int priority;

    private int attempts;

    protected CartEvent() {
    }

    public CartEvent(int quantity, String channel, int priority, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.channel = channel;
        this.priority = priority;
        this.attempts = attempts;
    }

    static CartEvent fromEvent(String payload) {
        return new CartEvent(1, "web", 3, 0);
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

    public int getQuantity() {
        return quantity;
    }

    public String getChannel() {
        return channel;
    }

    public int getPriority() {
        return priority;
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
