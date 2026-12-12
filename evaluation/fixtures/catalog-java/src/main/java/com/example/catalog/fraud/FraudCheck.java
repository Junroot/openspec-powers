package com.example.catalog.fraud;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "fraud_checks")
public class FraudCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String channel;

    private String region;

    private String locale;

    private String source;

    protected FraudCheck() {
    }

    public FraudCheck(String channel, String region, String locale, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.channel = channel;
        this.region = region;
        this.locale = locale;
        this.source = source;
    }

    static FraudCheck fromEvent(String payload) {
        return new FraudCheck("web", "KR", "ko-KR", "import");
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

    public String getLocale() {
        return locale;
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
