package com.example.catalog.experiment.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "experiment_settings")
public class ExperimentSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int priority;

    private String reason;

    private boolean active;

    protected ExperimentSetting() {
    }

    public ExperimentSetting(long points, int priority, String reason, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.priority = priority;
        this.reason = reason;
        this.active = active;
    }

    static ExperimentSetting fromEvent(String payload) {
        return new ExperimentSetting(0L, 3, "unspecified", true);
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

    public int getPriority() {
        return priority;
    }

    public String getReason() {
        return reason;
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
