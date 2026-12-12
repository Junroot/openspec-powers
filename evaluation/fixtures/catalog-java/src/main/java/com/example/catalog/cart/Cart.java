package com.example.catalog.cart;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int rating;

    private long amountCents;

    private String reference;

    private long weightGrams;

    protected Cart() {
    }

    public Cart(String title, int rating, long amountCents, String reference, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.rating = rating;
        this.amountCents = amountCents;
        this.reference = reference;
        this.weightGrams = weightGrams;
    }

    static Cart fromEvent(String payload) {
        return new Cart(payload, 0, 0L, "n/a", 0L);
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

    public int getRating() {
        return rating;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public String getReference() {
        return reference;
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
