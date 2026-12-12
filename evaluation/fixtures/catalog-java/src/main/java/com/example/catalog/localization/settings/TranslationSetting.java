package com.example.catalog.localization.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "translation_settings")
public class TranslationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private long points;

    private int quantity;

    private String source;

    private Long itemId;

    protected TranslationSetting() {
    }

    public TranslationSetting(long points, int quantity, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.points = points;
        this.quantity = quantity;
        this.source = source;
        this.itemId = itemId;
    }

    static TranslationSetting fromEvent(String payload) {
        return new TranslationSetting(0L, 1, "import", null);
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

    public long getPoints() {
        return points;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getSource() {
        return source;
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
