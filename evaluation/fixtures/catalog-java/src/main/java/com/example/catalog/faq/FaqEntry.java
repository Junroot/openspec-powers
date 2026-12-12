package com.example.catalog.faq;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "faq_entries")
public class FaqEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private long points;

    private long amountCents;

    private int attempts;

    private long weightGrams;

    protected FaqEntry() {
    }

    public FaqEntry(int rating, long points, long amountCents, int attempts, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.points = points;
        this.amountCents = amountCents;
        this.attempts = attempts;
        this.weightGrams = weightGrams;
    }

    static FaqEntry fromEvent(String payload) {
        return new FaqEntry(0, 0L, 0L, 0, 0L);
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

    public long getPoints() {
        return points;
    }

    public long getAmountCents() {
        return amountCents;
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
