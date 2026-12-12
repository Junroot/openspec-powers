package com.example.catalog.compare;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "comparisons")
public class Comparison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String reason;

    private boolean active;

    private String locale;

    protected Comparison() {
    }

    public Comparison(int rating, String reason, boolean active, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.reason = reason;
        this.active = active;
        this.locale = locale;
    }

    static Comparison fromEvent(String payload) {
        return new Comparison(0, "unspecified", true, "ko-KR");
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

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
