package com.example.catalog.notification.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notification_events")
public class NotificationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String reason;

    private long amountCents;

    private String source;

    protected NotificationEvent() {
    }

    public NotificationEvent(String channel, String reason, long amountCents, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.reason = reason;
        this.amountCents = amountCents;
        this.source = source;
    }

    static NotificationEvent fromEvent(String payload) {
        return new NotificationEvent("web", "unspecified", 0L, "import");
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

    public long getAmountCents() {
        return amountCents;
    }

    public String getSource() {
        return source;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
