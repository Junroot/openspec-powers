package com.example.catalog.review;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int priority;

    private String reason;

    protected Review() {
    }

    public Review(String note, int priority, String reason) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.priority = priority;
        this.reason = reason;
    }

    static Review fromEvent(String payload) {
        return new Review(payload, 3, "unspecified");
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

    public String getNote() {
        return note;
    }

    public int getPriority() {
        return priority;
    }

    public String getReason() {
        return reason;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
