package com.example.catalog.affiliate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "affiliates")
public class Affiliate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String reason;

    private boolean active;

    private String locale;

    private int attempts;

    private Long itemId;

    protected Affiliate() {
    }

    public Affiliate(int rating, String reason, boolean active, String locale, int attempts, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.reason = reason;
        this.active = active;
        this.locale = locale;
        this.attempts = attempts;
        this.itemId = itemId;
    }

    static Affiliate fromEvent(String payload) {
        return new Affiliate(0, "unspecified", true, "ko-KR", 0, null);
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

    public String getReason() {
        return reason;
    }

    public boolean isActive() {
        return active;
    }

    public String getLocale() {
        return locale;
    }

    public int getAttempts() {
        return attempts;
    }

    public Long getItemId() {
        return itemId;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
