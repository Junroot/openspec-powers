package com.example.catalog.compliance;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "compliance_cases")
public class ComplianceCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private String channel;

    private long amountCents;

    protected ComplianceCase() {
    }

    public ComplianceCase(long points, String channel, long amountCents) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.channel = channel;
        this.amountCents = amountCents;
    }

    static ComplianceCase fromEvent(String payload) {
        return new ComplianceCase(0L, "web", 0L);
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

    public long getPoints() {
        return points;
    }

    public String getChannel() {
        return channel;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
