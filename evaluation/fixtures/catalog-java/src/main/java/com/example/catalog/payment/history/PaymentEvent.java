package com.example.catalog.payment.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "payment_events")
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String region;

    private Long customerId;

    protected PaymentEvent() {
    }

    public PaymentEvent(String title, String region, Long customerId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.region = region;
        this.customerId = customerId;
    }

    static PaymentEvent fromEvent(String payload) {
        return new PaymentEvent(payload, "KR", null);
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

    public String getRegion() {
        return region;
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
