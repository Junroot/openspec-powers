package com.example.catalog.delivery.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "delivery_slot_events")
public class DeliverySlotEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int rating;

    private int quantity;

    private String label;

    private String source;

    private Long itemId;

    protected DeliverySlotEvent() {
    }

    public DeliverySlotEvent(String title, int rating, int quantity, String label, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.rating = rating;
        this.quantity = quantity;
        this.label = label;
        this.source = source;
        this.itemId = itemId;
    }

    static DeliverySlotEvent fromEvent(String payload) {
        return new DeliverySlotEvent(payload, 0, 1, payload, "import", null);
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

    public int getQuantity() {
        return quantity;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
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
