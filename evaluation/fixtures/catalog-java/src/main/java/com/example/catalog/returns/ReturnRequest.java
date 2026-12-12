package com.example.catalog.returns;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "return_requests")
public class ReturnRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private Long customerId;

    private String reference;

    protected ReturnRequest() {
    }

    public ReturnRequest(String channel, Long customerId, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.customerId = customerId;
        this.reference = reference;
    }

    static ReturnRequest fromEvent(String payload) {
        return new ReturnRequest("web", null, "n/a");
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

    public String getChannel() {
        return channel;
    }

    public Long getCustomerId() {
        return customerId;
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
