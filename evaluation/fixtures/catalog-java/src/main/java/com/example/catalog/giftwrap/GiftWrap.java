package com.example.catalog.giftwrap;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_wraps")
public class GiftWrap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String channel;

    private long weightGrams;

    private Long itemId;

    protected GiftWrap() {
    }

    public GiftWrap(int rating, String channel, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.channel = channel;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static GiftWrap fromEvent(String payload) {
        return new GiftWrap(0, "web", 0L, null);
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

    public int getRating() {
        return rating;
    }

    public String getChannel() {
        return channel;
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
