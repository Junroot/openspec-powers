package com.example.catalog.delivery;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "delivery_slots")
public class DeliverySlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private String channel;

    private long weightGrams;

    protected DeliverySlot() {
    }

    public DeliverySlot(int quantity, String channel, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.channel = channel;
        this.weightGrams = weightGrams;
    }

    static DeliverySlot fromEvent(String payload) {
        return new DeliverySlot(1, "web", 0L);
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
