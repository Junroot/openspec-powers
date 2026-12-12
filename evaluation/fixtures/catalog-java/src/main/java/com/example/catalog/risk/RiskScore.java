package com.example.catalog.risk;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "risk_scores")
public class RiskScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int quantity;

    private String reason;

    private int attempts;

    private long weightGrams;

    protected RiskScore() {
    }

    public RiskScore(String title, int quantity, String reason, int attempts, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.quantity = quantity;
        this.reason = reason;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
    }

    static RiskScore fromEvent(String payload) {
        return new RiskScore(payload, 1, "unspecified", 0, 0L);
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

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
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
