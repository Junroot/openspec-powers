package com.example.catalog.audit.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "audit_entry_events")
public class AuditEntryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int quantity;

    private String reason;

    private String reference;

    private String source;

    protected AuditEntryEvent() {
    }

    public AuditEntryEvent(String title, int quantity, String reason, String reference, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.quantity = quantity;
        this.reason = reason;
        this.reference = reference;
        this.source = source;
    }

    static AuditEntryEvent fromEvent(String payload) {
        return new AuditEntryEvent(payload, 1, "unspecified", "n/a", "import");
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

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getReference() {
        return reference;
    }

    public String getSource() {
        return source;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
