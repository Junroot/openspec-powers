package com.example.catalog.faq.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "faq_entry_settings")
public class FaqEntrySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int priority;

    private String region;

    private String locale;

    protected FaqEntrySetting() {
    }

    public FaqEntrySetting(int priority, String region, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.priority = priority;
        this.region = region;
        this.locale = locale;
    }

    static FaqEntrySetting fromEvent(String payload) {
        return new FaqEntrySetting(3, "KR", "ko-KR");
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

    public String getRegion() {
        return region;
    }

    public String getLocale() {
        return locale;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
