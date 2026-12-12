package com.example.catalog.cart.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "cart_settings")
public class CartSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String channel;

    private Long customerId;

    protected CartSetting() {
    }

    public CartSetting(long points, String channel, Long customerId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.channel = channel;
        this.customerId = customerId;
    }

    static CartSetting fromEvent(String payload) {
        return new CartSetting(0L, "web", null);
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

    public String getChannel() {
        return channel;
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
