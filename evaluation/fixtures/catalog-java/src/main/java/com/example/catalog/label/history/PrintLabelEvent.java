package com.example.catalog.label.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "print_label_events")
public class PrintLabelEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int priority;

    private String region;

    private String locale;

    protected PrintLabelEvent() {
    }

    public PrintLabelEvent(int priority, String region, String locale) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.priority = priority;
        this.region = region;
        this.locale = locale;
    }

    static PrintLabelEvent fromEvent(String payload) {
        return new PrintLabelEvent(3, "KR", "ko-KR");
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

    public int getPriority() {
        return priority;
    }

    public String getRegion() {
        return region;
    }

    public String getLocale() {
        return locale;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
