package com.example.catalog.experiment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "experiments")
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String channel;

    private boolean active;

    protected Experiment() {
    }

    public Experiment(long points, String channel, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.channel = channel;
        this.active = active;
    }

    static Experiment fromEvent(String payload) {
        return new Experiment(0L, "web", true);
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

    public String getChannel() {
        return channel;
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
