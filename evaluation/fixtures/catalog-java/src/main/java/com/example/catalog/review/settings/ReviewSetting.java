package com.example.catalog.review.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "review_settings")
public class ReviewSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private int quantity;

    private long amountCents;

    private String locale;

    protected ReviewSetting() {
    }

    public ReviewSetting(int rating, int quantity, long amountCents, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.quantity = quantity;
        this.amountCents = amountCents;
        this.locale = locale;
    }

    static ReviewSetting fromEvent(String payload) {
        return new ReviewSetting(0, 1, 0L, "ko-KR");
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

    public int getQuantity() {
        return quantity;
    }

    public long getAmountCents() {
        return amountCents;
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
