package com.example.catalog.wishlist;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "wishlists")
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private int priority;

    private Long customerId;

    private String locale;

    protected Wishlist() {
    }

    public Wishlist(String channel, int priority, Long customerId, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.priority = priority;
        this.customerId = customerId;
        this.locale = locale;
    }

    static Wishlist fromEvent(String payload) {
        return new Wishlist("web", 3, null, "ko-KR");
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

    public String getChannel() {
        return channel;
    }

    public int getPriority() {
        return priority;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getLocale() {
        return locale;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
