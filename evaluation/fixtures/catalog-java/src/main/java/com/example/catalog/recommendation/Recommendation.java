package com.example.catalog.recommendation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "recommendations")
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String channel;

    private String region;

    private long amountCents;

    private Long customerId;

    private Long itemId;

    protected Recommendation() {
    }

    public Recommendation(int rating, String channel, String region, long amountCents, Long customerId, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.channel = channel;
        this.region = region;
        this.amountCents = amountCents;
        this.customerId = customerId;
        this.itemId = itemId;
    }

    static Recommendation fromEvent(String payload) {
        return new Recommendation(0, "web", "KR", 0L, null, null);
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

    public String getRegion() {
        return region;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public Long getCustomerId() {
        return customerId;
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
