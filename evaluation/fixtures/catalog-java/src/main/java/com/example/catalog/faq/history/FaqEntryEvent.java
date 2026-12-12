package com.example.catalog.faq.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "faq_entry_events")
public class FaqEntryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int rating;

    private long points;

    private String region;

    protected FaqEntryEvent() {
    }

    public FaqEntryEvent(String note, int rating, long points, String region) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.rating = rating;
        this.points = points;
        this.region = region;
    }

    static FaqEntryEvent fromEvent(String payload) {
        return new FaqEntryEvent(payload, 0, 0L, "KR");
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

    public long getPoints() {
        return points;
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
