package com.example.catalog.partner.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "partner_settings")
public class PartnerSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int quantity;

    private long amountCents;

    private boolean active;

    private String reference;

    protected PartnerSetting() {
    }

    public PartnerSetting(String note, int quantity, long amountCents, boolean active, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.quantity = quantity;
        this.amountCents = amountCents;
        this.active = active;
        this.reference = reference;
    }

    static PartnerSetting fromEvent(String payload) {
        return new PartnerSetting(payload, 1, 0L, true, "n/a");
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

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isActive() {
        return active;
    }

    public String getReference() {
        return reference;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
