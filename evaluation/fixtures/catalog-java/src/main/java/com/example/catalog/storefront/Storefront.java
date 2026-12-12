package com.example.catalog.storefront;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "storefronts")
public class Storefront {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String region;

    private Long customerId;

    private boolean active;

    protected Storefront() {
    }

    public Storefront(String title, String region, Long customerId, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.region = region;
        this.customerId = customerId;
        this.active = active;
    }

    static Storefront fromEvent(String payload) {
        return new Storefront(payload, "KR", null, true);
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

    public String getTitle() {
        return title;
    }

    public String getRegion() {
        return region;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
