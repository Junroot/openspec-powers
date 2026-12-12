package com.example.catalog.procurement.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "purchase_request_settings")
public class PurchaseRequestSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private Long customerId;

    private String locale;

    private String reference;

    private String source;

    private Long itemId;

    protected PurchaseRequestSetting() {
    }

    public PurchaseRequestSetting(Long customerId, String locale, String reference, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.customerId = customerId;
        this.locale = locale;
        this.reference = reference;
        this.source = source;
        this.itemId = itemId;
    }

    static PurchaseRequestSetting fromEvent(String payload) {
        return new PurchaseRequestSetting(null, "ko-KR", "n/a", "import", null);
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

    public Long getCustomerId() {
        return customerId;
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
