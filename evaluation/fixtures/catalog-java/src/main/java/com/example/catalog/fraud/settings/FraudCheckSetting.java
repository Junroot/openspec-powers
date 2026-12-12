package com.example.catalog.fraud.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "fraud_check_settings")
public class FraudCheckSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private long points;

    private String label;

    private String region;

    private String reason;

    protected FraudCheckSetting() {
    }

    public FraudCheckSetting(String title, long points, String label, String region, String reason) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.points = points;
        this.label = label;
        this.region = region;
        this.reason = reason;
    }

    static FraudCheckSetting fromEvent(String payload) {
        return new FraudCheckSetting(payload, 0L, payload, "KR", "unspecified");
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

    public long getPoints() {
        return points;
    }

    public String getLabel() {
        return label;
    }

    public String getRegion() {
        return region;
    }

    public String getReason() {
        return reason;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
