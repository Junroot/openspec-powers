package com.example.catalog.audit;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "audit_entries")
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String region;

    private Long customerId;

    private String source;

    protected AuditEntry() {
    }

    public AuditEntry(String region, Long customerId, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.region = region;
        this.customerId = customerId;
        this.source = source;
    }

    static AuditEntry fromEvent(String payload) {
        return new AuditEntry("KR", null, "import");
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

    public String getRegion() {
        return region;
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
