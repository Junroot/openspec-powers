package com.example.catalog.pickup;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "pickup_points")
public class PickupPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private Long customerId;

    private boolean active;

    private String locale;

    private long weightGrams;

    private Long itemId;

    protected PickupPoint() {
    }

    public PickupPoint(Long customerId, boolean active, String locale, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.customerId = customerId;
        this.active = active;
        this.locale = locale;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static PickupPoint fromEvent(String payload) {
        return new PickupPoint(null, true, "ko-KR", 0L, null);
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

    public Long getCustomerId() {
        return customerId;
    }

    public boolean isActive() {
        return active;
    }

    public String getLocale() {
        return locale;
    }

    public long getWeightGrams() {
        return weightGrams;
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
