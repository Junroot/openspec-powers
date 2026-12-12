package com.example.catalog.loyalty.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "loyalty_events")
public class LoyaltyEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String note;

    private String reference;

    private Long itemId;

    protected LoyaltyEvent() {
    }

    public LoyaltyEvent(String title, String note, String reference, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.note = note;
        this.reference = reference;
        this.itemId = itemId;
    }

    static LoyaltyEvent fromEvent(String payload) {
        return new LoyaltyEvent(payload, payload, "n/a", null);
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

    public String getNote() {
        return note;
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
