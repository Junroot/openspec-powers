package com.example.catalog.media;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "media_assets")
public class MediaAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String channel;

    private String reason;

    private String reference;

    private Long itemId;

    protected MediaAsset() {
    }

    public MediaAsset(String note, String channel, String reason, String reference, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.channel = channel;
        this.reason = reason;
        this.reference = reference;
        this.itemId = itemId;
    }

    static MediaAsset fromEvent(String payload) {
        return new MediaAsset(payload, "web", "unspecified", "n/a", null);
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

    public String getChannel() {
        return channel;
    }

    public String getReason() {
        return reason;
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
