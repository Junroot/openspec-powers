package com.example.catalog.wishlist.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "wishlist_settings")
public class WishlistSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int priority;

    private String reason;

    private String reference;

    private String source;

    private long weightGrams;

    protected WishlistSetting() {
    }

    public WishlistSetting(int priority, String reason, String reference, String source, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.priority = priority;
        this.reason = reason;
        this.reference = reference;
        this.source = source;
        this.weightGrams = weightGrams;
    }

    static WishlistSetting fromEvent(String payload) {
        return new WishlistSetting(3, "unspecified", "n/a", "import", 0L);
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

    public int getPriority() {
        return priority;
    }

    public String getReason() {
        return reason;
    }

    public String getReference() {
        return reference;
    }

    public String getSource() {
        return source;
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
