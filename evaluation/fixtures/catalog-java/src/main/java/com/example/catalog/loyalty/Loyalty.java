package com.example.catalog.loyalty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "loyalties")
public class Loyalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private long amountCents;

    private String locale;

    private int attempts;

    protected Loyalty() {
    }

    public Loyalty(long points, long amountCents, String locale, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.amountCents = amountCents;
        this.locale = locale;
        this.attempts = attempts;
    }

    static Loyalty fromEvent(String payload) {
        return new Loyalty(0L, 0L, "ko-KR", 0);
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

    public long getAmountCents() {
        return amountCents;
    }

    public String getLocale() {
        return locale;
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
