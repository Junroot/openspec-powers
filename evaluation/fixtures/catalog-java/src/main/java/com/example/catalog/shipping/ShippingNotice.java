package com.example.catalog.shipping;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shipping_notices")
public class ShippingNotice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long orderId;
    private String carrier;
    private Instant shippedAt;
    private String customerZone;
    private Instant reminderSentAt;

    protected ShippingNotice() {
    }

    public ShippingNotice(Long orderId, String carrier, Instant shippedAt, String customerZone) {
        this.orderId = orderId;
        this.carrier = carrier;
        this.shippedAt = shippedAt;
        this.customerZone = customerZone;
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getCarrier() {
        return carrier;
    }

    public Instant getShippedAt() {
        return shippedAt;
    }

    public String getCustomerZone() {
        return customerZone;
    }

    public Instant getReminderSentAt() {
        return reminderSentAt;
    }

    public void markReminderSent(Instant at) {
        this.reminderSentAt = at;
    }
}
