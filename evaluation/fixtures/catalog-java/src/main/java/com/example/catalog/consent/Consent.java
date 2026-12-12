package com.example.catalog.consent;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "consents")
public class Consent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String region;

    private Long customerId;

    private String source;

    private long weightGrams;

    private Long itemId;

    protected Consent() {
    }

    public Consent(String region, Long customerId, String source, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.region = region;
        this.customerId = customerId;
        this.source = source;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static Consent fromEvent(String payload) {
        return new Consent("KR", null, "import", 0L, null);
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

    public String getRegion() {
        return region;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getSource() {
        return source;
    }

    public long getWeightGrams() {
        return weightGrams;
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
