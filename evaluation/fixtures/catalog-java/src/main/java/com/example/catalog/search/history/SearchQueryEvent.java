package com.example.catalog.search.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "search_query_events")
public class SearchQueryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String label;

    private String channel;

    private long amountCents;

    private boolean active;

    private Long itemId;

    protected SearchQueryEvent() {
    }

    public SearchQueryEvent(int rating, String label, String channel, long amountCents, boolean active, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.label = label;
        this.channel = channel;
        this.amountCents = amountCents;
        this.active = active;
        this.itemId = itemId;
    }

    static SearchQueryEvent fromEvent(String payload) {
        return new SearchQueryEvent(0, payload, "web", 0L, true, null);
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

    public String getLabel() {
        return label;
    }

    public String getChannel() {
        return channel;
    }

    public long getAmountCents() {
        return amountCents;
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
