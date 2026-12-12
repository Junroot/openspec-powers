package com.example.catalog.label;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "print_labels")
public class PrintLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private boolean active;

    private int attempts;

    private String source;

    protected PrintLabel() {
    }

    public PrintLabel(String label, boolean active, int attempts, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.active = active;
        this.attempts = attempts;
        this.source = source;
    }

    static PrintLabel fromEvent(String payload) {
        return new PrintLabel(payload, true, 0, "import");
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

    public boolean isActive() {
        return active;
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
