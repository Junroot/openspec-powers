package com.example.catalog.question.history;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "product_question_events")
public class ProductQuestionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private String title;

    private int quantity;

    private int priority;

    private String source;

    private Long itemId;

    protected ProductQuestionEvent() {
    }

    public ProductQuestionEvent(String title, int quantity, int priority, String source, Long itemId) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.title = title;
        this.quantity = quantity;
        this.priority = priority;
        this.source = source;
        this.itemId = itemId;
    }

    static ProductQuestionEvent fromEvent(String payload) {
        return new ProductQuestionEvent(payload, 1, 3, "import", null);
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

    public int getQuantity() {
        return quantity;
    }

    public int getPriority() {
        return priority;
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
