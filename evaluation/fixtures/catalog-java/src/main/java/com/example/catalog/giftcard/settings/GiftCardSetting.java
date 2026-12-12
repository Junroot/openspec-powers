package com.example.catalog.giftcard.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_card_settings")
public class GiftCardSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int quantity;

    private String label;

    private long amountCents;

    private boolean active;

    private Long itemId;

    protected GiftCardSetting() {
    }

    public GiftCardSetting(long points, int quantity, String label, long amountCents, boolean active, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.quantity = quantity;
        this.label = label;
        this.amountCents = amountCents;
        this.active = active;
        this.itemId = itemId;
    }

    static GiftCardSetting fromEvent(String payload) {
        return new GiftCardSetting(0L, 1, payload, 0L, true, null);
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

    public long getPoints() {
        return points;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getLabel() {
        return label;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isActive() {
        return active;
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
