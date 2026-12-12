package com.example.catalog.alert.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "stock_alert_events")
public class StockAlertEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String region;

    private String reference;

    private int attempts;

    private String source;

    protected StockAlertEvent() {
    }

    public StockAlertEvent(String note, String region, String reference, int attempts, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.region = region;
        this.reference = reference;
        this.attempts = attempts;
        this.source = source;
    }

    static StockAlertEvent fromEvent(String payload) {
        return new StockAlertEvent(payload, "KR", "n/a", 0, "import");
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

    public String getRegion() {
        return region;
    }

    public String getReference() {
        return reference;
    }

    public int getAttempts() {
        return attempts;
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
