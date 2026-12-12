package com.example.catalog.survey.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "survey_events")
public class SurveyEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String note;

    private int quantity;

    private int priority;

    private boolean active;

    private String locale;

    private Long itemId;

    protected SurveyEvent() {
    }

    public SurveyEvent(String note, int quantity, int priority, boolean active, String locale, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.note = note;
        this.quantity = quantity;
        this.priority = priority;
        this.active = active;
        this.locale = locale;
        this.itemId = itemId;
    }

    static SurveyEvent fromEvent(String payload) {
        return new SurveyEvent(payload, 1, 3, true, "ko-KR", null);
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

    public int getQuantity() {
        return quantity;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isActive() {
        return active;
    }

    public String getLocale() {
        return locale;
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
