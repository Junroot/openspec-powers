package com.example.catalog.waitlist.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "waitlist_events")
public class WaitlistEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int quantity;

    private Long customerId;

    private String locale;

    private String reference;

    protected WaitlistEvent() {
    }

    public WaitlistEvent(int quantity, Long customerId, String locale, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.quantity = quantity;
        this.customerId = customerId;
        this.locale = locale;
        this.reference = reference;
    }

    static WaitlistEvent fromEvent(String payload) {
        return new WaitlistEvent(1, null, "ko-KR", "n/a");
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

    public Long getCustomerId() {
        return customerId;
    }

    public String getLocale() {
        return locale;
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
