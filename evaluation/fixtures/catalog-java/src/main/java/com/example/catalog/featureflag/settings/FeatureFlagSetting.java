package com.example.catalog.featureflag.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "feature_flag_settings")
public class FeatureFlagSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int quantity;

    private String region;

    private String reference;

    private int attempts;

    private Long itemId;

    protected FeatureFlagSetting() {
    }

    public FeatureFlagSetting(String note, int quantity, String region, String reference, int attempts, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.quantity = quantity;
        this.region = region;
        this.reference = reference;
        this.attempts = attempts;
        this.itemId = itemId;
    }

    static FeatureFlagSetting fromEvent(String payload) {
        return new FeatureFlagSetting(payload, 1, "KR", "n/a", 0, null);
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

    public int getQuantity() {
        return quantity;
    }

    public String getRegion() {
        return region;
    }

    public String getReference() {
        return reference;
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
