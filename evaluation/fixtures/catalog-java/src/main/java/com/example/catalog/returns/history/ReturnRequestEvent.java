package com.example.catalog.returns.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "return_request_events")
public class ReturnRequestEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String label;

    private int priority;

    private boolean active;

    private String source;

    protected ReturnRequestEvent() {
    }

    public ReturnRequestEvent(long points, String label, int priority, boolean active, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.label = label;
        this.priority = priority;
        this.active = active;
        this.source = source;
    }

    static ReturnRequestEvent fromEvent(String payload) {
        return new ReturnRequestEvent(0L, payload, 3, true, "import");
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

    public String getLabel() {
        return label;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isActive() {
        return active;
    }

    public String getSource() {
        return source;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
