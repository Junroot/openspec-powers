package com.example.catalog.content.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "content_page_settings")
public class ContentPageSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int priority;

    private String source;

    private long weightGrams;

    protected ContentPageSetting() {
    }

    public ContentPageSetting(String title, int priority, String source, long weightGrams) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.priority = priority;
        this.source = source;
        this.weightGrams = weightGrams;
    }

    static ContentPageSetting fromEvent(String payload) {
        return new ContentPageSetting(payload, 3, "import", 0L);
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

    public int getPriority() {
        return priority;
    }

    public String getSource() {
        return source;
    }

    public long getWeightGrams() {
        return weightGrams;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
