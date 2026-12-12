package com.example.catalog.recommendation.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "recommendation_events")
public class RecommendationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private String reason;

    private long amountCents;

    private String source;

    private Long itemId;

    protected RecommendationEvent() {
    }

    public RecommendationEvent(String label, String reason, long amountCents, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.reason = reason;
        this.amountCents = amountCents;
        this.source = source;
        this.itemId = itemId;
    }

    static RecommendationEvent fromEvent(String payload) {
        return new RecommendationEvent(payload, "unspecified", 0L, "import", null);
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

    public String getLabel() {
        return label;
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
