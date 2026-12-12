package com.example.catalog.notification.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notification_settings")
public class NotificationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String reason;

    private long amountCents;

    protected NotificationSetting() {
    }

    public NotificationSetting(long points, String reason, long amountCents) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.reason = reason;
        this.amountCents = amountCents;
    }

    static NotificationSetting fromEvent(String payload) {
        return new NotificationSetting(0L, "unspecified", 0L);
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

    public long getPoints() {
        return points;
    }

    public String getReason() {
        return reason;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
