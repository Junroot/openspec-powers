package com.example.catalog.order;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long itemId;
    private int quantity;
    private long amountWon;
    private Instant createdAt;
    private Instant dueAt;
    private String customerZone;

    protected Order() {
    }

    public Order(Long itemId, int quantity, long amountWon, Instant createdAt) {
        this.itemId = itemId;
        this.quantity = quantity;
        this.amountWon = amountWon;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getAmountWon() {
        return amountWon;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public String getCustomerZone() {
        return customerZone;
    }

    public void setCustomerZone(String customerZone) {
        this.customerZone = customerZone;
    }
}
