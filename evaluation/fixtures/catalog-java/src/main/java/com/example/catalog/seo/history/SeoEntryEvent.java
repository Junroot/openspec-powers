package com.example.catalog.seo.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "seo_entry_events")
public class SeoEntryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String label;

    private String region;

    private String locale;

    protected SeoEntryEvent() {
    }

    public SeoEntryEvent(long points, String label, String region, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.label = label;
        this.region = region;
        this.locale = locale;
    }

    static SeoEntryEvent fromEvent(String payload) {
        return new SeoEntryEvent(0L, payload, "KR", "ko-KR");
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

    public String getLabel() {
        return label;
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
