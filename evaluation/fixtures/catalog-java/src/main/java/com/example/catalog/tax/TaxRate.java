package com.example.catalog.tax;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tax_rates")
public class TaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private long amountCents;

    private boolean active;

    private int attempts;

    private long weightGrams;

    protected TaxRate() {
    }

    public TaxRate(int rating, long amountCents, boolean active, int attempts, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.amountCents = amountCents;
        this.active = active;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
    }

    static TaxRate fromEvent(String payload) {
        return new TaxRate(0, 0L, true, 0, 0L);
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

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isActive() {
        return active;
    }

    public int getAttempts() {
        return attempts;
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
