package com.example.catalog.fraud.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "fraud_check_events")
public class FraudCheckEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String note;

    private boolean active;

    protected FraudCheckEvent() {
    }

    public FraudCheckEvent(String title, String note, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.note = note;
        this.active = active;
    }

    static FraudCheckEvent fromEvent(String payload) {
        return new FraudCheckEvent(payload, payload, true);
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

    public String getTitle() {
        return title;
    }

    public String getNote() {
        return note;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
