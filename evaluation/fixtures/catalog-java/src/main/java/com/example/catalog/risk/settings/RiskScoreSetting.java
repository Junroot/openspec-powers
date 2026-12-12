package com.example.catalog.risk.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "risk_score_settings")
public class RiskScoreSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private String channel;

    private String reference;

    protected RiskScoreSetting() {
    }

    public RiskScoreSetting(String title, String channel, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.channel = channel;
        this.reference = reference;
    }

    static RiskScoreSetting fromEvent(String payload) {
        return new RiskScoreSetting(payload, "web", "n/a");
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

    public String getChannel() {
        return channel;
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
