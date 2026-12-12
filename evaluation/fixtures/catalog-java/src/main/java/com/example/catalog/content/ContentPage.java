package com.example.catalog.content;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "content_pages")
public class ContentPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private String label;

    private String reference;

    protected ContentPage() {
    }

    public ContentPage(int quantity, String label, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.label = label;
        this.reference = reference;
    }

    static ContentPage fromEvent(String payload) {
        return new ContentPage(1, payload, "n/a");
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

    public String getLabel() {
        return label;
    }

    public String getReference() {
        return reference;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
