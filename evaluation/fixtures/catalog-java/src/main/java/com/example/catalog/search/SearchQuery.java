package com.example.catalog.search;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "search_queries")
public class SearchQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private String label;

    private boolean active;

    private Long itemId;

    protected SearchQuery() {
    }

    public SearchQuery(String note, String label, boolean active, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.label = label;
        this.active = active;
        this.itemId = itemId;
    }

    static SearchQuery fromEvent(String payload) {
        return new SearchQuery(payload, payload, true, null);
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

    public String getNote() {
        return note;
    }

    public String getLabel() {
        return label;
    }

    public boolean isActive() {
        return active;
    }

    public Long getItemId() {
        return itemId;
    }

    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    public void close() {
        this.status = "CLOSED";
    }
}
