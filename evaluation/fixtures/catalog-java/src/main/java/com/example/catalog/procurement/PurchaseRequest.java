package com.example.catalog.procurement;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private long points;

    private long amountCents;

    protected PurchaseRequest() {
    }

    public PurchaseRequest(String note, long points, long amountCents) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.points = points;
        this.amountCents = amountCents;
    }

    static PurchaseRequest fromEvent(String payload) {
        return new PurchaseRequest(payload, 0L, 0L);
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

    public long getPoints() {
        return points;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
