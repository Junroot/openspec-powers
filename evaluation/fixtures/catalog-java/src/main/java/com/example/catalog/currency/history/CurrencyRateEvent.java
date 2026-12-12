package com.example.catalog.currency.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "currency_rate_events")
public class CurrencyRateEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int quantity;

    private String reason;

    private int attempts;

    private String source;

    protected CurrencyRateEvent() {
    }

    public CurrencyRateEvent(String note, int quantity, String reason, int attempts, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.quantity = quantity;
        this.reason = reason;
        this.attempts = attempts;
        this.source = source;
    }

    static CurrencyRateEvent fromEvent(String payload) {
        return new CurrencyRateEvent(payload, 1, "unspecified", 0, "import");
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

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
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
