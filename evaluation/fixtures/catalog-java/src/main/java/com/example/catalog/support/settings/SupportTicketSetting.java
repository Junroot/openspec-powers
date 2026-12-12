package com.example.catalog.support.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "support_ticket_settings")
public class SupportTicketSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private int quantity;

    private String channel;

    private int priority;

    private long weightGrams;

    protected SupportTicketSetting() {
    }

    public SupportTicketSetting(int rating, int quantity, String channel, int priority, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.quantity = quantity;
        this.channel = channel;
        this.priority = priority;
        this.weightGrams = weightGrams;
    }

    static SupportTicketSetting fromEvent(String payload) {
        return new SupportTicketSetting(0, 1, "web", 3, 0L);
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

    public int getQuantity() {
        return quantity;
    }

    public String getChannel() {
        return channel;
    }

    public int getPriority() {
        return priority;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
