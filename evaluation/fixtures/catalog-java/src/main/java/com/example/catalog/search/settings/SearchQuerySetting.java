package com.example.catalog.search.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "search_query_settings")
public class SearchQuerySetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private String region;

    private String source;

    private long weightGrams;

    private Long itemId;

    protected SearchQuerySetting() {
    }

    public SearchQuerySetting(int rating, String region, String source, long weightGrams, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.region = region;
        this.source = source;
        this.weightGrams = weightGrams;
        this.itemId = itemId;
    }

    static SearchQuerySetting fromEvent(String payload) {
        return new SearchQuerySetting(0, "KR", "import", 0L, null);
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

    public String getRegion() {
        return region;
    }

    public String getSource() {
        return source;
    }

    public long getWeightGrams() {
        return weightGrams;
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
