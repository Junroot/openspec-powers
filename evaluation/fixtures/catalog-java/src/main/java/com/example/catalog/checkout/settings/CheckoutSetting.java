package com.example.catalog.checkout.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "checkout_settings")
public class CheckoutSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String region;

    private String locale;

    private String reference;

    private int attempts;

    protected CheckoutSetting() {
    }

    public CheckoutSetting(String region, String locale, String reference, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.region = region;
        this.locale = locale;
        this.reference = reference;
        this.attempts = attempts;
    }

    static CheckoutSetting fromEvent(String payload) {
        return new CheckoutSetting("KR", "ko-KR", "n/a", 0);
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

    public String getRegion() {
        return region;
    }

    public String getLocale() {
        return locale;
    }

    public String getReference() {
        return reference;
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
