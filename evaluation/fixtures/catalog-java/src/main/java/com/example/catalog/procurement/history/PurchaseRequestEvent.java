package com.example.catalog.procurement.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "purchase_request_events")
public class PurchaseRequestEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String reason;

    private String locale;

    private String reference;

    private String source;

    protected PurchaseRequestEvent() {
    }

    public PurchaseRequestEvent(String channel, String reason, String locale, String reference, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.reason = reason;
        this.locale = locale;
        this.reference = reference;
        this.source = source;
    }

    static PurchaseRequestEvent fromEvent(String payload) {
        return new PurchaseRequestEvent("web", "unspecified", "ko-KR", "n/a", "import");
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

    public String getReason() {
        return reason;
    }

    public String getLocale() {
        return locale;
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
