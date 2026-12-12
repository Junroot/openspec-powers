package com.example.catalog.tax.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tax_rate_events")
public class TaxRateEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String reason;

    private boolean active;

    private String reference;

    private Long itemId;

    protected TaxRateEvent() {
    }

    public TaxRateEvent(String note, String reason, boolean active, String reference, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.reason = reason;
        this.active = active;
        this.reference = reference;
        this.itemId = itemId;
    }

    static TaxRateEvent fromEvent(String payload) {
        return new TaxRateEvent(payload, "unspecified", true, "n/a", null);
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

    public boolean isActive() {
        return active;
    }

    public String getReference() {
        return reference;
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
