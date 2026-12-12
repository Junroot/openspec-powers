package com.example.catalog.rating;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "rating_summaries")
public class RatingSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private Long customerId;

    private String locale;

    private String source;

    protected RatingSummary() {
    }

    public RatingSummary(Long customerId, String locale, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.customerId = customerId;
        this.locale = locale;
        this.source = source;
    }

    static RatingSummary fromEvent(String payload) {
        return new RatingSummary(null, "ko-KR", "import");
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

    public Long getCustomerId() {
        return customerId;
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
