package com.example.catalog.featureflag;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "feature_flags")
public class FeatureFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long points;

    private int priority;

    private int attempts;

    protected FeatureFlag() {
    }

    public FeatureFlag(String title, long points, int priority, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.points = points;
        this.priority = priority;
        this.attempts = attempts;
    }

    static FeatureFlag fromEvent(String payload) {
        return new FeatureFlag(payload, 0L, 3, 0);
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

    public long getPoints() {
        return points;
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
