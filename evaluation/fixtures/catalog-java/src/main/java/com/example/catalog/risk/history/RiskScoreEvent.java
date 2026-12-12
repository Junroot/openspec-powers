package com.example.catalog.risk.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "risk_score_events")
public class RiskScoreEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int quantity;

    private String label;

    private boolean active;

    protected RiskScoreEvent() {
    }

    public RiskScoreEvent(long points, int quantity, String label, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.quantity = quantity;
        this.label = label;
        this.active = active;
    }

    static RiskScoreEvent fromEvent(String payload) {
        return new RiskScoreEvent(0L, 1, payload, true);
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

    public int getQuantity() {
        return quantity;
    }

    public String getLabel() {
        return label;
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
