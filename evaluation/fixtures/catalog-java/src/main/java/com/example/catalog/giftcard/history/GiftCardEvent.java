package com.example.catalog.giftcard.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_card_events")
public class GiftCardEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long amountCents;

    private String source;

    private long weightGrams;

    private Long itemId;

    protected GiftCardEvent() {
    }

    public GiftCardEvent(long amountCents, String source, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.amountCents = amountCents;
        this.source = source;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static GiftCardEvent fromEvent(String payload) {
        return new GiftCardEvent(0L, "import", 0L, null);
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

    public long getAmountCents() {
        return amountCents;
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
