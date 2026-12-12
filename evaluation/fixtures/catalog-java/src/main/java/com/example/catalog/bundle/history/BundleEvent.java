package com.example.catalog.bundle.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "bundle_events")
public class BundleEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int rating;

    private String label;

    private String region;

    protected BundleEvent() {
    }

    public BundleEvent(String note, int rating, String label, String region) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.rating = rating;
        this.label = label;
        this.region = region;
    }

    static BundleEvent fromEvent(String payload) {
        return new BundleEvent(payload, 0, payload, "KR");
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

    public int getRating() {
        return rating;
    }

    public String getLabel() {
        return label;
    }

    public String getRegion() {
        return region;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
