package com.example.catalog.support.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "support_ticket_events")
public class SupportTicketEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String reason;

    private long weightGrams;

    protected SupportTicketEvent() {
    }

    public SupportTicketEvent(String note, String reason, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.reason = reason;
        this.weightGrams = weightGrams;
    }

    static SupportTicketEvent fromEvent(String payload) {
        return new SupportTicketEvent(payload, "unspecified", 0L);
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

    public String getReason() {
        return reason;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
