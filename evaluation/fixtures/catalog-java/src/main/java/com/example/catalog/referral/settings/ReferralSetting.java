package com.example.catalog.referral.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "referral_settings")
public class ReferralSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int priority;

    private boolean active;

    private String locale;

    private Long itemId;

    protected ReferralSetting() {
    }

    public ReferralSetting(int priority, boolean active, String locale, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.priority = priority;
        this.active = active;
        this.locale = locale;
        this.itemId = itemId;
    }

    static ReferralSetting fromEvent(String payload) {
        return new ReferralSetting(3, true, "ko-KR", null);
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

    public boolean isActive() {
        return active;
    }

    public String getLocale() {
        return locale;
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
