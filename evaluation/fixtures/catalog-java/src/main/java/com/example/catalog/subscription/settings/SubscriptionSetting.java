package com.example.catalog.subscription.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "subscription_settings")
public class SubscriptionSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String label;

    private String channel;

    private Long customerId;

    private String source;

    protected SubscriptionSetting() {
    }

    public SubscriptionSetting(String title, String label, String channel, Long customerId, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.label = label;
        this.channel = channel;
        this.customerId = customerId;
        this.source = source;
    }

    static SubscriptionSetting fromEvent(String payload) {
        return new SubscriptionSetting(payload, payload, "web", null, "import");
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

    public String getLabel() {
        return label;
    }

    public String getChannel() {
        return channel;
    }

    public Long getCustomerId() {
        return customerId;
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
