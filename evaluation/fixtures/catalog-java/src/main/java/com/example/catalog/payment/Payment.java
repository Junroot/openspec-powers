package com.example.catalog.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String reason;

    private long amountCents;

    private boolean active;

    protected Payment() {
    }

    public Payment(String note, String reason, long amountCents, boolean active) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.reason = reason;
        this.amountCents = amountCents;
        this.active = active;
    }

    static Payment fromEvent(String payload) {
        return new Payment(payload, "unspecified", 0L, true);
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

    public long getAmountCents() {
        return amountCents;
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
