package com.example.catalog.seo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "seo_entries")
public class SeoEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String label;

    private String channel;

    private long amountCents;

    private Long customerId;

    protected SeoEntry() {
    }

    public SeoEntry(String title, String label, String channel, long amountCents, Long customerId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.label = label;
        this.channel = channel;
        this.amountCents = amountCents;
        this.customerId = customerId;
    }

    static SeoEntry fromEvent(String payload) {
        return new SeoEntry(payload, payload, "web", 0L, null);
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

    public String getLabel() {
        return label;
    }

    public String getChannel() {
        return channel;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
