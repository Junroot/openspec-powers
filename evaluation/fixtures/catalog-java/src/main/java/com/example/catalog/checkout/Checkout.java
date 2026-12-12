package com.example.catalog.checkout;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "checkouts")
public class Checkout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String region;

    private Long customerId;

    private String locale;

    protected Checkout() {
    }

    public Checkout(String region, Long customerId, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.region = region;
        this.customerId = customerId;
        this.locale = locale;
    }

    static Checkout fromEvent(String payload) {
        return new Checkout("KR", null, "ko-KR");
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

    public Long getCustomerId() {
        return customerId;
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
