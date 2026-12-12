package com.example.catalog.question;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "product_questions")
public class ProductQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int rating;

    private int quantity;

    private boolean active;

    private String reference;

    private Long itemId;

    protected ProductQuestion() {
    }

    public ProductQuestion(String note, int rating, int quantity, boolean active, String reference, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.rating = rating;
        this.quantity = quantity;
        this.active = active;
        this.reference = reference;
        this.itemId = itemId;
    }

    static ProductQuestion fromEvent(String payload) {
        return new ProductQuestion(payload, 0, 1, true, "n/a", null);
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

    public String getNote() {
        return note;
    }

    public int getRating() {
        return rating;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isActive() {
        return active;
    }

    public String getReference() {
        return reference;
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
