package com.example.catalog.media.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "media_asset_settings")
public class MediaAssetSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private int priority;

    private String reason;

    private Long customerId;

    private long weightGrams;

    private Long itemId;

    protected MediaAssetSetting() {
    }

    public MediaAssetSetting(String label, int priority, String reason, Long customerId, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.priority = priority;
        this.reason = reason;
        this.customerId = customerId;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static MediaAssetSetting fromEvent(String payload) {
        return new MediaAssetSetting(payload, 3, "unspecified", null, 0L, null);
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

    public String getLabel() {
        return label;
    }

    public int getPriority() {
        return priority;
    }

    public String getReason() {
        return reason;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public long getWeightGrams() {
        return weightGrams;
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
