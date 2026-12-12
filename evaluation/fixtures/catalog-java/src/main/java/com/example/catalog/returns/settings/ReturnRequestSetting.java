package com.example.catalog.returns.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "return_request_settings")
public class ReturnRequestSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String reason;

    private String reference;

    private int attempts;

    private Long itemId;

    protected ReturnRequestSetting() {
    }

    public ReturnRequestSetting(String channel, String reason, String reference, int attempts, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.reason = reason;
        this.reference = reference;
        this.attempts = attempts;
        this.itemId = itemId;
    }

    static ReturnRequestSetting fromEvent(String payload) {
        return new ReturnRequestSetting("web", "unspecified", "n/a", 0, null);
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

    public String getChannel() {
        return channel;
    }

    public String getReason() {
        return reason;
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
