package com.example.catalog.preorder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "preorders")
public class Preorder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private String reason;

    private int attempts;

    private String source;

    protected Preorder() {
    }

    public Preorder(String label, String reason, int attempts, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.reason = reason;
        this.attempts = attempts;
        this.source = source;
    }

    static Preorder fromEvent(String payload) {
        return new Preorder(payload, "unspecified", 0, "import");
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

    public String getLabel() {
        return label;
    }

    public String getReason() {
        return reason;
    }

    public int getAttempts() {
        return attempts;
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
