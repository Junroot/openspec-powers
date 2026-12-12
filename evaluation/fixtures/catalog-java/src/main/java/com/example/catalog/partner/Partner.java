package com.example.catalog.partner;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "partners")
public class Partner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int rating;

    private String region;

    private String reference;

    protected Partner() {
    }

    public Partner(String title, int rating, String region, String reference) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.rating = rating;
        this.region = region;
        this.reference = reference;
    }

    static Partner fromEvent(String payload) {
        return new Partner(payload, 0, "KR", "n/a");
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

    public int getRating() {
        return rating;
    }

    public String getRegion() {
        return region;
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
