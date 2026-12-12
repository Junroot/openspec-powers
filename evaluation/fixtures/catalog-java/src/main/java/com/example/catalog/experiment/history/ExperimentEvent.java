package com.example.catalog.experiment.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "experiment_events")
public class ExperimentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int rating;

    private String label;

    private String locale;

    private int attempts;

    protected ExperimentEvent() {
    }

    public ExperimentEvent(String title, int rating, String label, String locale, int attempts) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.rating = rating;
        this.label = label;
        this.locale = locale;
        this.attempts = attempts;
    }

    static ExperimentEvent fromEvent(String payload) {
        return new ExperimentEvent(payload, 0, payload, "ko-KR", 0);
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

    public String getLabel() {
        return label;
    }

    public String getLocale() {
        return locale;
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
