package com.example.catalog.giftcard;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_cards")
public class GiftCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long points;

    private int quantity;

    private int attempts;

    private Long itemId;

    protected GiftCard() {
    }

    public GiftCard(String title, long points, int quantity, int attempts, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.points = points;
        this.quantity = quantity;
        this.attempts = attempts;
        this.itemId = itemId;
    }

    static GiftCard fromEvent(String payload) {
        return new GiftCard(payload, 0L, 1, 0, null);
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

    public long getPoints() {
        return points;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAttempts() {
        return attempts;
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
