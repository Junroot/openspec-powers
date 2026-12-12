package com.example.catalog.address.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "address_book_events")
public class AddressBookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String label;

    private int priority;

    private int attempts;

    private String source;

    protected AddressBookEvent() {
    }

    public AddressBookEvent(String label, int priority, int attempts, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.label = label;
        this.priority = priority;
        this.attempts = attempts;
        this.source = source;
    }

    static AddressBookEvent fromEvent(String payload) {
        return new AddressBookEvent(payload, 3, 0, "import");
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

    public int getPriority() {
        return priority;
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
