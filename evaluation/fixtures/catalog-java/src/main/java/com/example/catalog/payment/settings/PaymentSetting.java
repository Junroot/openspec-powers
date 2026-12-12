package com.example.catalog.payment.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "payment_settings")
public class PaymentSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String region;

    private String reason;

    private String locale;

    private String source;

    private Long itemId;

    protected PaymentSetting() {
    }

    public PaymentSetting(String channel, String region, String reason, String locale, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.region = region;
        this.reason = reason;
        this.locale = locale;
        this.source = source;
        this.itemId = itemId;
    }

    static PaymentSetting fromEvent(String payload) {
        return new PaymentSetting("web", "KR", "unspecified", "ko-KR", "import", null);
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

    public String getRegion() {
        return region;
    }

    public String getReason() {
        return reason;
    }

    public String getLocale() {
        return locale;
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
