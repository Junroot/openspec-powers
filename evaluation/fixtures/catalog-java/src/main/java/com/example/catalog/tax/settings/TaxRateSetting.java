package com.example.catalog.tax.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tax_rate_settings")
public class TaxRateSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long amountCents;

    private String reference;

    protected TaxRateSetting() {
    }

    public TaxRateSetting(String title, long amountCents, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.amountCents = amountCents;
        this.reference = reference;
    }

    static TaxRateSetting fromEvent(String payload) {
        return new TaxRateSetting(payload, 0L, "n/a");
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

    public long getAmountCents() {
        return amountCents;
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
