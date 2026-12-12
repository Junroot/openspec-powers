package com.example.catalog.currency.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "currency_rate_settings")
public class CurrencyRateSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private int priority;

    private Long customerId;

    private boolean active;

    protected CurrencyRateSetting() {
    }

    public CurrencyRateSetting(int rating, int priority, Long customerId, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.priority = priority;
        this.customerId = customerId;
        this.active = active;
    }

    static CurrencyRateSetting fromEvent(String payload) {
        return new CurrencyRateSetting(0, 3, null, true);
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

    public int getRating() {
        return rating;
    }

    public int getPriority() {
        return priority;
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
