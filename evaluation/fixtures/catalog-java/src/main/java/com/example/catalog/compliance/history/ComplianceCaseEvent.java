package com.example.catalog.compliance.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "compliance_case_events")
public class ComplianceCaseEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String channel;

    private String region;

    private long amountCents;

    private String locale;

    protected ComplianceCaseEvent() {
    }

    public ComplianceCaseEvent(int rating, String channel, String region, long amountCents, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.channel = channel;
        this.region = region;
        this.amountCents = amountCents;
        this.locale = locale;
    }

    static ComplianceCaseEvent fromEvent(String payload) {
        return new ComplianceCaseEvent(0, "web", "KR", 0L, "ko-KR");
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

    public int getRating() {
        return rating;
    }

    public String getChannel() {
        return channel;
    }

    public String getRegion() {
        return region;
    }

    public long getAmountCents() {
        return amountCents;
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
