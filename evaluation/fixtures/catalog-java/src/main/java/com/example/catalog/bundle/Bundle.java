package com.example.catalog.bundle;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "bundles")
public class Bundle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int quantity;

    private int priority;

    private String reference;

    private String source;

    protected Bundle() {
    }

    public Bundle(long points, int quantity, int priority, String reference, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.quantity = quantity;
        this.priority = priority;
        this.reference = reference;
        this.source = source;
    }

    static Bundle fromEvent(String payload) {
        return new Bundle(0L, 1, 3, "n/a", "import");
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

    public int getPriority() {
        return priority;
    }

    public String getReference() {
        return reference;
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
