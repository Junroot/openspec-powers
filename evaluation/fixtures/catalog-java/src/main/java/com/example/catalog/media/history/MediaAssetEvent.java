package com.example.catalog.media.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "media_asset_events")
public class MediaAssetEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private int priority;

    private String reference;

    private Long itemId;

    protected MediaAssetEvent() {
    }

    public MediaAssetEvent(int quantity, int priority, String reference, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.priority = priority;
        this.reference = reference;
        this.itemId = itemId;
    }

    static MediaAssetEvent fromEvent(String payload) {
        return new MediaAssetEvent(1, 3, "n/a", null);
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

    public int getQuantity() {
        return quantity;
    }

    public int getPriority() {
        return priority;
    }

    public String getReference() {
        return reference;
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
