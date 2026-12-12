package com.example.catalog.affiliate.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "affiliate_settings")
public class AffiliateSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private String source;

    private long weightGrams;

    protected AffiliateSetting() {
    }

    public AffiliateSetting(String label, String source, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.source = source;
        this.weightGrams = weightGrams;
    }

    static AffiliateSetting fromEvent(String payload) {
        return new AffiliateSetting(payload, "import", 0L);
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

    public String getSource() {
        return source;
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
