package com.example.catalog.membership;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String reference;

    private int attempts;

    protected Membership() {
    }

    public Membership(int rating, String reference, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.reference = reference;
        this.attempts = attempts;
    }

    static Membership fromEvent(String payload) {
        return new Membership(0, "n/a", 0);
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

    public int getRating() {
        return rating;
    }

    public String getReference() {
        return reference;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
