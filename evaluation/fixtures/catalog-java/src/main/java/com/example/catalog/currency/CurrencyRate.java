package com.example.catalog.currency;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "currency_rates")
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private int priority;

    private String locale;

    private Long itemId;

    protected CurrencyRate() {
    }

    public CurrencyRate(int quantity, int priority, String locale, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.priority = priority;
        this.locale = locale;
        this.itemId = itemId;
    }

    static CurrencyRate fromEvent(String payload) {
        return new CurrencyRate(1, 3, "ko-KR", null);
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

    public int getQuantity() {
        return quantity;
    }

    public int getPriority() {
        return priority;
    }

    public String getLocale() {
        return locale;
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
