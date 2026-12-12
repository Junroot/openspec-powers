package com.example.catalog.alert;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "stock_alerts")
public class StockAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status;

    private Instant createdAt;

    private int rating;

    private long points;

    private String source;

    protected StockAlert() {
    }

    public StockAlert(int rating, long points, String source) {
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.rating = rating;
        this.points = points;
        this.source = source;
    }

    static StockAlert fromEvent(String payload) {
        return new StockAlert(0, 0L, "import");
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

    public long getPoints() {
        return points;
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
